package ru.fa.boardclub.service;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.*;
import java.util.*;

@Service
public class StatisticsService {
    private final UserRepository users;
    private final GameRepository games;
    private final EventRepository events;
    private final BookingRepository bookings;
    private final Clock clock;

    public StatisticsService(UserRepository users, GameRepository games, EventRepository events, BookingRepository bookings, Clock clock) {
        this.users = users;
        this.games = games;
        this.events = events;
        this.bookings = bookings;
        this.clock = clock;
    }

    public record Summary(long users, long games, long events, long upcoming, long ongoing, long completed, long cancelled, long bookings, double averageWaitingHours, boolean hasBookings, double occupancy, List<GameStat> popularity) {
    }

    public record GameStat(String title, long count, int percent) {
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Summary summary() {
        List<GameEvent> all = events.findAllByOrderByStartsAtAsc();
        List<GameEvent> active = all.stream().filter(e -> !e.isCancelled()).toList();
        List<Booking> allBookings = bookings.findAll().stream().filter(b -> !b.getEvent().isCancelled()).toList();
        LocalDateTime now = LocalDateTime.now(clock);
        Map<Long, Long> counts = new HashMap<>();
        Map<Long, String> names = new HashMap<>();
        for (GameEvent e: active) {
            names.put(e.getGame().getId(), e.getGame().getTitle());
            counts.putIfAbsent(e.getGame().getId(), 0L);
        }
        double averageWaitingHours = allBookings.stream()
                .mapToLong(b -> Math.max(0, Duration.between(b.getCreatedAt(), b.getEvent().getStartsAt()).toMinutes()))
                .average().orElse(0) / 60.0;
        for (Booking booking : allBookings) {
            counts.merge(booking.getEvent().getGame().getId(), 1L, Long::sum);
        }
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        long capacity = active.stream().mapToLong(GameEvent::getCapacity).sum();
        List<GameStat> popularity = counts.entrySet().stream()
                .map(e -> new GameStat(names.get(e.getKey()), e.getValue(),
                        max == 0 ? 0 : (int) Math.round(100.0 * e.getValue() / max)))
                .sorted(Comparator.comparingLong(GameStat::count).reversed().thenComparing(GameStat::title))
                .toList();
        long upcoming = active.stream().filter(e -> e.getStartsAt().isAfter(now)).count();
        long completed = active.stream().filter(e -> e.isCompleted(now)).count();
        long ongoing = active.size() - upcoming - completed;
        long cancelled = all.size() - active.size();
        double occupancy = capacity == 0 ? 0 : 100.0 * allBookings.size() / capacity;
        return new Summary(users.count(), games.count(), all.size(), upcoming, ongoing,
                completed, cancelled, allBookings.size(), averageWaitingHours,
                !allBookings.isEmpty(), occupancy, popularity);
    }
}
