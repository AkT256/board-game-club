package ru.fa.boardclub.service;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import ru.fa.boardclub.web.Forms;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.*;
import java.util.*;

@Service
public class EventService {
    private final EventRepository events;
    private final GameRepository games;
    private final UserRepository users;
    private final BookingRepository bookings;
    private final Clock clock;

    public EventService(EventRepository events, GameRepository games, UserRepository users, BookingRepository bookings, Clock clock) {
        this.events = events;
        this.games = games;
        this.users = users;
        this.bookings = bookings;
        this.clock = clock;
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    public record EventRow(GameEvent event, long booked, boolean joined, boolean past, String status) {
        public long getFree() {
            return event.isCancelled() ? 0 : Math.max(0, event.getCapacity() - booked);
        }

        public boolean open() {
            return !past && !event.isCancelled();
        }
    }

    @Transactional(readOnly = true)
    public GameEvent event(Long id) {
        return events.findById(id).orElseThrow(() -> new DomainException("Игровая встреча не найдена."));
    }

    @Transactional(readOnly = true)
    public List<EventRow> list(String username, String q, String status, String sort) {
        UserAccount u = users.findByUsername(username).orElseThrow(() -> new DomainException("Учётная запись не найдена."));
        Set<Long> joined = new HashSet<>();
        bookings.findByUserIdOrderByEventStartsAtAsc(u.getId()).forEach(b -> joined.add(b.getEvent().getId()));
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] r: bookings.countsByEvent()) {
            counts.put((Long) r[0], (Long) r[1]);
        }
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        LocalDateTime now = now();
        Comparator<EventRow> date = Comparator.comparing((EventRow r) -> r.event().getStartsAt()).thenComparing(r -> r.event().getId());
        Comparator<EventRow> order = switch (sort == null ? "" : sort) {
            case "date_desc" -> date.reversed();
            case "free" -> Comparator.comparingLong(EventRow::getFree).reversed().thenComparing(date);
            case "name" -> Comparator.comparing((EventRow r) -> r.event().getTitle(), String.CASE_INSENSITIVE_ORDER).thenComparing(date);
            default -> date;
        };
        return events.findAllByOrderByStartsAtAsc().stream().filter(e -> (e.getTitle() + " " + e.getGame().getTitle() + " " + e.getLocation() + " " + e.getNotes()).toLowerCase(Locale.ROOT).contains(term))
                .map(e -> new EventRow(e, counts.getOrDefault(e.getId(), 0L), joined.contains(e.getId()), !e.getStartsAt().isAfter(now), e.statusLabel(now)))
                .filter(r -> switch (status == null ? "" : status) {
            case "upcoming" -> r.open();
            case "past" -> r.past() && !r.event().isCancelled();
            case "available" -> r.open() && r.getFree()> 0;
            case "cancelled" -> r.event().isCancelled();
            case "mine" -> r.joined();
            default -> true;
        }).sorted(order).toList();
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void saveEvent(Long id, Forms.Event f) {
        BoardGame game = games.findById(f.getGameId()).orElseThrow(() -> new DomainException("Выбранная игра не найдена."));
        if (!f.getStartsAt().isAfter(now())) {
            throw new DomainException("Дата встречи должна быть в будущем.");
        }
        GameEvent e = id == null ? new GameEvent(game, f.getTitle().trim(), f.getStartsAt(), f.getCapacity(), f.getLocation().trim(), clean(f.getNotes())) : lock(id);
        if (id != null) {
            ensureFuture(e);
        }
        if (id != null && bookings.countByEventId(id)> f.getCapacity()) {
            throw new DomainException("Количество мест меньше числа записанных участников.");
        }
        e.update(game, f.getTitle().trim(), f.getStartsAt(), f.getCapacity(), f.getLocation().trim(), clean(f.getNotes()));
        events.saveAndFlush(e);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void deleteEvent(Long id) {
        GameEvent e = lock(id);
        bookings.deleteForEvent(id);
        events.delete(e);
        events.flush();
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void cancelEvent(Long id) {
        GameEvent e = lock(id);
        ensureFuture(e);
        e.cancel();
    }

    @Transactional
    public void join(Long id, String username) {
        UserAccount u = users.lockByUsername(username).orElseThrow(() -> new DomainException("Учётная запись не найдена."));
        GameEvent e = lock(id);
        ensureFuture(e);
        if (bookings.existsByUserIdAndEventId(u.getId(), id)) {
            throw new DomainException("Вы уже записаны на встречу.");
        }
        if (bookings.countByEventId(id) >= e.getCapacity()) {
            throw new DomainException("Свободных мест нет.");
        }
        bookings.saveAndFlush(new Booking(u, e, now()));
    }

    @Transactional
    public void cancel(Long id, String username) {
        UserAccount u = users.lockByUsername(username).orElseThrow(() -> new DomainException("Учётная запись не найдена."));
        GameEvent e = lock(id);
        ensureFuture(e);
        Booking b = bookings.findByUserIdAndEventId(u.getId(), id).orElseThrow(() -> new DomainException("Ваша запись не найдена."));
        bookings.delete(b);
    }

    @Transactional(readOnly = true)
    public List<Booking> mine(String username) {
        UserAccount u = users.findByUsername(username).orElseThrow(() -> new DomainException("Учётная запись не найдена."));
        return bookings.findByUserIdOrderByEventStartsAtAsc(u.getId());
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional(readOnly = true)
    public List<Booking> participants(Long id) {
        event(id);
        return bookings.findByEventIdOrderByCreatedAtAsc(id);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void removeParticipant(Long eventId, Long bookingId) {
        GameEvent e = lock(eventId);
        ensureFuture(e);
        Booking b = bookings.findByIdAndEventId(bookingId, eventId).orElseThrow(() -> new DomainException("Запись участника не найдена."));
        bookings.delete(b);
    }

    private GameEvent lock(Long id) {
        return events.lockById(id).orElseThrow(() -> new DomainException("Игровая встреча не найдена."));
    }

    private void ensureFuture(GameEvent e) {
        if (e.isCancelled()) {
            throw new DomainException("Встреча отменена.");
        }
        if (!e.getStartsAt().isAfter(now())) {
            throw new DomainException("Встреча уже началась или завершилась.");
        }
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
