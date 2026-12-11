package ru.fa.boardclub.config;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.nio.charset.StandardCharsets;

@Component
public class DemoInitializer implements ApplicationRunner {
    private final UserRepository users;
    private final CategoryRepository categories;
    private final GameRepository games;
    private final EventRepository events;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final boolean demo;
    private final String adminPassword;

    public DemoInitializer(UserRepository users, CategoryRepository categories, GameRepository games, EventRepository events, BookingRepository bookings, PasswordEncoder encoder, Clock clock, @Value("${club.demo.enabled:false}") boolean demo, @Value("${CLUB_ADMIN_PASSWORD:}") String adminPassword) {
        this.users = users;
        this.categories = categories;
        this.games = games;
        this.events = events;
        this.bookings = bookings;
        this.encoder = encoder;
        this.clock = clock;
        this.demo = demo;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() != 0) {
            return;
        }
        String pw = demo && adminPassword.isBlank() ? "AdminDemo2026!" : adminPassword;
        if (pw.length()<8 || pw.getBytes(StandardCharsets.UTF_8).length> 72) {
            throw new IllegalStateException("Set CLUB_ADMIN_PASSWORD (8+ characters, max 72 UTF-8 bytes) or CLUB_DEMO=true for local demonstration.");
        }
        users.save(new UserAccount("admin", encoder.encode(pw), "Администратор клуба", "admin@clubmail.test", Role.ADMIN));
        Category strategy = categories.save(new Category("Стратегические"));
        Category family = categories.save(new Category("Семейные"));
        Category party = categories.save(new Category("Для компании"));
        Category economic = categories.save(new Category("Экономические"));
        Category cards = categories.save(new Category("Карточные"));
        Category logic = categories.save(new Category("Логические"));
        Category skill = categories.save(new Category("На ловкость"));
        if (!demo) {
            return;
        }
        users.save(new UserAccount("organizer", encoder.encode("Organizer2026!"), "Организатор клуба", "organizer@clubmail.test", Role.ORGANIZER));
        UserAccount player = users.save(new UserAccount("player", encoder.encode("PlayerDemo2026!"), "Участник клуба", "player@clubmail.test", Role.USER));
        BoardGame catan = games.save(new BoardGame("Колонизаторы", strategy, 3, 4, 90, "Развивайте поселения, обменивайтесь ресурсами и стройте дороги."));
        BoardGame ticket = games.save(new BoardGame("Билет на поезд", family, 2, 5, 60, "Создавайте железнодорожные маршруты и выполняйте задания."));
        BoardGame code = games.save(new BoardGame("Кодовые имена", party, 4, 8, 30, "Командная игра на ассоциации и поиск секретных слов."));
        BoardGame monopoly = games.save(new BoardGame("Монополия", economic, 2, 8, 90, "Покупка недвижимости, строительство и торговля."));
        games.save(new BoardGame("Каркассон", family, 2, 5, 45, "Стройте средневековые города, дороги и поля из плиток."));
        games.save(new BoardGame("UNO", cards, 2, 10, 30, "Карточная игра, в которой нужно первым избавиться от карт."));
        games.save(new BoardGame("Диксит", party, 3, 6, 30, "Игра на ассоциации с иллюстрированными картами."));
        games.save(new BoardGame("Мафия", party, 6, 12, 60, "Ролевая игра с обсуждением и голосованием."));
        games.save(new BoardGame("Дженга", skill, 2, 8, 20, "Игроки по очереди вытаскивают блоки из башни."));
        games.save(new BoardGame("Шахматы", logic, 2, 2, 60, "Настольная игра для двух игроков."));
        LocalDateTime now = LocalDateTime.now(clock);
        GameEvent first = events.save(new GameEvent(catan, "Играем в Колонизаторов", now.toLocalDate().plusDays(2).atTime(18, 30), 4, "Зал А, стол 1", "Правила объяснит организатор."));
        events.save(new GameEvent(ticket, "Билет на поезд", now.toLocalDate().plusDays(4).atTime(14, 0), 5, "Зал Б, стол 2", "Подходит новичкам."));
        events.save(new GameEvent(code, "Кодовые имена", now.toLocalDate().plusDays(5).atTime(19, 0), 8, "Зал А, стол 3", "Играем командами."));
        events.save(new GameEvent(monopoly, "Встреча по Монополии", now.toLocalDate().plusDays(7).atTime(18, 0), 6, "Зал Б, стол 1", "Можно прийти без опыта."));
        bookings.save(new Booking(player, first, now));
    }
}
