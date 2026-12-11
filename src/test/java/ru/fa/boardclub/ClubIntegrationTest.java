package ru.fa.boardclub;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import ru.fa.boardclub.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.concurrent.*;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClubIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired GameRepository games;
    @Autowired CategoryRepository categories;
    @Autowired EventRepository events;
    @Autowired BookingRepository bookings;
    @Autowired EventService eventService;
    @Autowired
    PasswordEncoder encoder;
    private Long firstCategory() {
        return categories.findAllByOrderByNameAsc().getFirst().getId();
    }

    private Long firstGame() {
        return games.findAllByOrderByTitleAsc().getFirst().getId();
    }

    private Long event(String title, int capacity, LocalDateTime date) {
        return events.saveAndFlush(new GameEvent(games.findById(firstGame()).orElseThrow(), title, date, capacity, "Зал тестирования", "")).getId();
    }

    @Test
    void anonymousAccessAndLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Вход в систему")));
        mvc.perform(get("/register")).andExpect(status().isOk());
        for (String url: List.of("/games", "/events", "/bookings", "/profile", "/about", "/admin/users", "/manage/games/new")) {
            mvc.perform(get(url)).andExpect(status().is3xxRedirection());
        }
        mvc.perform(formLogin("/login").user("PLAYER").password("PlayerDemo2026!")).andExpect(authenticated().withUsername("player").withRoles("USER")).andExpect(redirectedUrl("/games"));
        mvc.perform(formLogin("/login").user("player").password("wrong")).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void registrationHashesPasswordAndIgnoresInjectedRole() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "NewMember").param("fullName", "Новый игрок").param("email", "member@clubmail.test").param("password", "Password123!").param("confirmation", "Password123!").param("role", "ADMIN"))
                .andExpect(redirectedUrl("/login"));
        UserAccount u = users.findByUsername("newmember").orElseThrow();
        assertThat(u.getRole()).isEqualTo(Role.USER);
        assertThat(u.getPasswordHash()).isNotEqualTo("Password123!");
        assertThat(encoder.matches("Password123!", u.getPasswordHash())).isTrue();
        mvc.perform(post("/register").with(csrf()).param("username", "NEWMEMBER").param("fullName", "Повтор").param("email", "copy@clubmail.test").param("password", "Password123!").param("confirmation", "Password123!"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"));
        mvc.perform(post("/register").with(csrf()).param("username", "broken").param("fullName", "Имя").param("email", "bad").param("password", "123").param("confirmation", "456"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"));
    }

    @Test
    void accessMatrixAndTemplates() throws Exception {
        Long eventId = events.findAllByOrderByStartsAtAsc().getFirst().getId();
        for (String url: List.of("/games", "/events", "/bookings", "/profile", "/about")) {
            mvc.perform(get(url).with(user("player").roles("USER"))).andExpect(status().isOk());
        }
        for (String url: List.of("/manage/games/new", "/manage/events/new", "/manage/games/" + firstGame() + "/edit", "/manage/events/" + eventId + "/participants")) {
            mvc.perform(get(url).with(user("player").roles("USER"))).andExpect(status().isForbidden());
            mvc.perform(get(url).with(user("organizer").roles("ORGANIZER"))).andExpect(status().isOk());
        }
        for (String url: List.of("/admin/users", "/admin/categories", "/admin/statistics", "/admin/categories/" + firstCategory() + "/edit")) {
            mvc.perform(get(url).with(user("organizer").roles("ORGANIZER"))).andExpect(status().isForbidden());
            mvc.perform(get(url).with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        }
        mvc.perform(get("/games").with(user("player").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"game-details\"")));
        mvc.perform(get("/events").with(user("player").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"calendar-grid\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-date=")));
        mvc.perform(get("/admin/statistics").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Состояние встреч")));
        mvc.perform(get("/manage/games/99999999/edit").with(user("admin").roles("ADMIN"))).andExpect(status().isNotFound());
        mvc.perform(post("/manage/games/save").with(user("player").roles("USER")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/manage/games/save").with(user("organizer").roles("ORGANIZER"))).andExpect(status().isForbidden());
    }

    @Test
    void catalogCrudValidationAndEscaping() throws Exception {
        String title = "Тестовая игра <script>alert(1)</script>";
        mvc.perform(post("/manage/games/save").with(user("organizer").roles("ORGANIZER")).with(csrf())
                .param("title", title).param("categoryId", firstCategory().toString()).param("minPlayers", "2").param("maxPlayers", "5").param("durationMinutes", "60").param("description", "Тестовое описание"))
                .andExpect(redirectedUrl("/games"));
        BoardGame game = games.findAllByOrderByTitleAsc().stream().filter(g -> g.getTitle().equals(title)).findFirst().orElseThrow();
        mvc.perform(get("/games").with(user("player").roles("USER")).param("q", "Тестовая игра").param("players", "3"))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("&lt;script&gt;"))).andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<script>alert(1)</script>"))));
        mvc.perform(get("/games").with(user("player").roles("USER")).param("q", "' OR 1=1 --")).andExpect(status().isOk()).andExpect(model().attribute("games", org.hamcrest.Matchers.empty()));
        mvc.perform(post("/manage/games/save").with(user("organizer").roles("ORGANIZER")).with(csrf())
                .param("id", game.getId().toString()).param("title", "Игра после изменения").param("categoryId", firstCategory().toString()).param("minPlayers", "5").param("maxPlayers", "2").param("durationMinutes", "45").param("description", "Описание"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"));
        mvc.perform(post("/manage/games/save").with(user("organizer").roles("ORGANIZER")).with(csrf())
                .param("id", game.getId().toString()).param("title", "Игра после изменения").param("categoryId", firstCategory().toString()).param("minPlayers", "2").param("maxPlayers", "4").param("durationMinutes", "45").param("description", "Описание"))
                .andExpect(redirectedUrl("/games"));
        assertThat(games.findById(game.getId()).orElseThrow().getTitle()).isEqualTo("Игра после изменения");
        mvc.perform(post("/manage/games/{id}/delete", game.getId()).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(redirectedUrl("/games"));
        assertThat(games.existsById(game.getId())).isFalse();
    }

    @Test
    void bookingsRejectDuplicatesOverbookingAndPastEvents() throws Exception {
        Long id = event("Тест вместимости", 1, eventService.now().plusDays(3));
        Long past = event("Прошедшая встреча", 3, eventService.now().minusDays(1));
        mvc.perform(post("/events/{id}/join", id).with(user("player").roles("USER")).with(csrf())).andExpect(flash().attributeExists("success"));
        mvc.perform(post("/events/{id}/join", id).with(user("player").roles("USER")).with(csrf())).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/events/{id}/join", id).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/events/{id}/join", past).with(user("player").roles("USER")).with(csrf())).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/events/{id}/cancel", id).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(flash().attributeExists("error"));
        assertThat(bookings.countByEventId(id)).isEqualTo(1);
        mvc.perform(post("/events/{id}/cancel", id).with(user("player").roles("USER")).with(csrf())).andExpect(flash().attributeExists("success"));
        assertThat(bookings.countByEventId(id)).isZero();
    }

    @Test
    void eventCrudAndCapacityProtection() throws Exception {
        String date = eventService.now().plusDays(10).withSecond(0).withNano(0).toString();
        mvc.perform(post("/manage/events/save").with(user("organizer").roles("ORGANIZER")).with(csrf()).param("title", "CRUD встреча").param("gameId", firstGame().toString()).param("startsAt", date).param("capacity", "2").param("location", "Тестовый зал").param("notes", ""))
                .andExpect(redirectedUrl("/events"));
        Long id = events.findAllByOrderByStartsAtAsc().stream().filter(e -> e.getTitle().equals("CRUD встреча")).findFirst().orElseThrow().getId();
        eventService.join(id, "player");
        eventService.join(id, "organizer");
        mvc.perform(post("/manage/events/save").with(user("organizer").roles("ORGANIZER")).with(csrf()).param("id", id.toString()).param("title", "CRUD встреча").param("gameId", firstGame().toString()).param("startsAt", date).param("capacity", "1").param("location", "Тестовый зал"))
                .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"));
        mvc.perform(post("/manage/events/save").with(user("organizer").roles("ORGANIZER")).with(csrf()).param("id", id.toString()).param("title", "Обновлённая встреча").param("gameId", firstGame().toString()).param("startsAt", date).param("capacity", "3").param("location", "Новый зал"))
                .andExpect(redirectedUrl("/events"));
        assertThat(events.findById(id).orElseThrow().getTitle()).isEqualTo("Обновлённая встреча");
        mvc.perform(post("/manage/events/{id}/delete", id).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(flash().attributeExists("success"));
        assertThat(events.existsById(id)).isFalse();
        assertThat(bookings.countByEventId(id)).isZero();
    }

    @Test
    void concurrentJoinCannotExceedCapacity() throws Exception {
        Long id = event("Параллельная запись", 1, eventService.now().plusDays(5));
        CountDownLatch ready = new CountDownLatch(2), start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> player = () -> attemptJoin(id, "player", ready, start);
            Callable<Boolean> organizer = () -> attemptJoin(id, "organizer", ready, start);
            Future<Boolean> a = pool.submit(player), b = pool.submit(organizer);
            boolean bothReady = ready.await(5, TimeUnit.SECONDS);
            start.countDown();
            assertThat(bothReady).isTrue();
            assertThat(List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS))).containsExactlyInAnyOrder(true, false);
        }
        assertThat(bookings.countByEventId(id)).isEqualTo(1);
    }

    private boolean attemptJoin(Long id, String user, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        try {
            eventService.join(id, user);
            return true;
        } catch (DomainException e) {
            return false;
        }
    }

    @Test
    void categoryCrudAndRoleChangesInvalidateOldSession() throws Exception {
        mvc.perform(post("/admin/categories/save").with(user("admin").roles("ADMIN")).with(csrf()).param("name", "Тестовый жанр")).andExpect(redirectedUrl("/admin/categories"));
        Long cat = categories.findAllByOrderByNameAsc().stream().filter(c -> c.getName().equals("Тестовый жанр")).findFirst().orElseThrow().getId();
        mvc.perform(post("/admin/categories/save").with(user("admin").roles("ADMIN")).with(csrf()).param("id", cat.toString()).param("name", "Новый жанр")).andExpect(redirectedUrl("/admin/categories"));
        mvc.perform(post("/admin/categories/{id}/delete", cat).with(user("admin").roles("ADMIN")).with(csrf())).andExpect(redirectedUrl("/admin/categories"));
        assertThat(categories.existsById(cat)).isFalse();
        UserAccount u = users.saveAndFlush(new UserAccount("rolecheck", encoder.encode("RoleCheck2026!"), "Тест ролей", "role@clubmail.test", Role.ORGANIZER));
        MvcResult login = mvc.perform(formLogin("/login").user("rolecheck").password("RoleCheck2026!")).andExpect(authenticated().withRoles("ORGANIZER")).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();
        mvc.perform(post("/admin/users/{id}/role", u.getId()).with(user("admin").roles("ADMIN")).with(csrf()).param("role", "USER")).andExpect(redirectedUrl("/admin/users"));
        assertThat(users.findById(u.getId()).orElseThrow().getRole()).isEqualTo(Role.USER);
        mvc.perform(get("/manage/games/new").session(session)).andExpect(redirectedUrl("/login?changed"));
    }

    @Test
    void cancellationKeepsHistoryAndBlocksNewBookings() throws Exception {
        Long id = event("Встреча для отмены", 4, eventService.now().plusDays(3));
        eventService.join(id, "player");
        mvc.perform(post("/manage/events/{id}/cancel", id).with(user("player").roles("USER")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post("/manage/events/{id}/cancel", id).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(flash().attributeExists("success"));
        assertThat(events.findById(id).orElseThrow().isCancelled()).isTrue();
        assertThat(bookings.countByEventId(id)).isEqualTo(1);
        mvc.perform(post("/events/{id}/join", id).with(user("organizer").roles("ORGANIZER")).with(csrf())).andExpect(flash().attributeExists("error"));
        mvc.perform(get("/events").with(user("player").roles("USER")).param("status", "cancelled")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Встреча для отмены")));
        mvc.perform(get("/bookings").with(user("player").roles("USER"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Отменена")));
        var result = mvc.perform(get("/admin/statistics").with(user("admin").roles("ADMIN"))).andExpect(status().isOk()).andReturn();
        var summary = (ru.fa.boardclub.service.StatisticsService.Summary) result.getModelAndView().getModel().get("stats");
        assertThat(summary.cancelled()).isPositive();
        assertThat(summary.events()).isEqualTo(summary.upcoming() + summary.ongoing() + summary.completed() + summary.cancelled());
        mvc.perform(get("/manage/events/{id}/edit", id).with(user("organizer").roles("ORGANIZER")))
                .andExpect(redirectedUrl("/events"));
        mvc.perform(post("/manage/events/{id}/cancel", id).with(user("organizer").roles("ORGANIZER")).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        assertThat(summary.bookings()).isEqualTo(bookings.findAll().stream().filter(b -> !b.getEvent().isCancelled()).count());
    }

    @Test
    void cancellationReturnsToSchedule() throws Exception {
        Long id = event("Возврат к расписанию", 4, eventService.now().plusDays(3));
        eventService.join(id, "player");
        mvc.perform(post("/events/{id}/cancel", id).with(user("player").roles("USER")).with(csrf()).param("source", "events").param("q", "test").param("status", "all").param("sort", "date"))
                .andExpect(redirectedUrl("/events?q=test&status=all&sort=date")).andExpect(flash().attributeExists("success"));
        assertThat(bookings.countByEventId(id)).isZero();
    }
}
