package ru.fa.boardclub.web;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import ru.fa.boardclub.domain.*;
import java.time.LocalDateTime;

// Формы не содержат полей роли и владельца записи.
public final class Forms {
    private Forms() {
    }

    public static class Registration {
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_]{3,32}", message = "Логин: 3–32 латинских символа, цифры или _")
        private String username;
        @NotBlank
        @Size(min = 8, max = 64, message = "Пароль должен содержать 8–64 символа")
        private String password;
        @NotBlank
        private String confirmation;
        @NotBlank(message = "Укажите ФИО")
        @Size(max = 100, message = "ФИО: максимум 100 символов")
        private String fullName;
        @NotBlank(message = "Укажите электронную почту")
        @Email(message = "Введите корректный адрес электронной почты")
        @Size(max = 150, message = "Почта: максимум 150 символов")
        private String email;
        public String getUsername() {
            return username;
        }

        public void setUsername(String v) {
            username = v;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String v) {
            password = v;
        }

        public String getConfirmation() {
            return confirmation;
        }

        public void setConfirmation(String v) {
            confirmation = v;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String v) {
            fullName = v;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String v) {
            email = v;
        }
    }

    public static class Profile {
        @NotBlank(message = "Укажите ФИО")
        @Size(max = 100, message = "ФИО: максимум 100 символов")
        private String fullName;
        @NotBlank(message = "Укажите электронную почту")
        @Email(message = "Введите корректный адрес электронной почты")
        @Size(max = 150, message = "Почта: максимум 150 символов")
        private String email;
        public Profile() {
        }

        public Profile(UserAccount u) {
            fullName = u.getFullName();
            email = u.getEmail();
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String v) {
            fullName = v;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String v) {
            email = v;
        }
    }

    public static class Game {
        @NotBlank(message = "Укажите название")
        @Size(max = 120, message = "Название: максимум 120 символов")
        private String title;
        @NotNull(message = "Выберите категорию")
        private Long categoryId;
        @NotNull(message = "Укажите минимум игроков")
        @Min(value = 1, message = "Минимум игроков – 1")
        @Max(value = 100, message = "Максимум игроков – 100")
        private Integer minPlayers;
        @NotNull(message = "Укажите максимум игроков")
        @Min(value = 1, message = "Минимум игроков – 1")
        @Max(value = 100, message = "Максимум игроков – 100")
        private Integer maxPlayers;
        @NotNull(message = "Укажите длительность игры")
        @Min(value = 1, message = "Длительность – от 1 минуты")
        @Max(value = 1440, message = "Длительность – не более 1440 минут")
        private Integer durationMinutes;
        @NotBlank(message = "Укажите описание")
        @Size(max = 2000, message = "Описание: максимум 2000 символов")
        private String description;
        public Game() {
        }

        public Game(BoardGame g) {
            title = g.getTitle();
            categoryId = g.getCategory().getId();
            minPlayers = g.getMinPlayers();
            maxPlayers = g.getMaxPlayers();
            durationMinutes = g.getDurationMinutes();
            description = g.getDescription();
        }
        @AssertTrue(message = "Максимум игроков не может быть меньше минимума")
        public boolean isPlayerRangeValid() {
            return minPlayers == null || maxPlayers == null || maxPlayers >= minPlayers;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String v) {
            title = v;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Long v) {
            categoryId = v;
        }

        public Integer getMinPlayers() {
            return minPlayers;
        }

        public void setMinPlayers(Integer v) {
            minPlayers = v;
        }

        public Integer getMaxPlayers() {
            return maxPlayers;
        }

        public void setMaxPlayers(Integer v) {
            maxPlayers = v;
        }

        public Integer getDurationMinutes() {
            return durationMinutes;
        }

        public void setDurationMinutes(Integer v) {
            durationMinutes = v;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String v) {
            description = v;
        }
    }

    public static class Event {
        @NotNull(message = "Выберите игру")
        private Long gameId;
        @NotBlank(message = "Укажите название")
        @Size(max = 120, message = "Название: максимум 120 символов")
        private String title;
        @NotNull(message = "Укажите дату и время")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private LocalDateTime startsAt;
        @NotNull(message = "Укажите количество мест")
        @Min(value = 1, message = "Количество мест – от 1")
        @Max(value = 100, message = "Количество мест – не более 100")
        private Integer capacity;
        @NotBlank(message = "Укажите место проведения")
        @Size(max = 150, message = "Место проведения: максимум 150 символов")
        private String location;
        @Size(max = 1000)
        private String notes = "";
        public Event() {
        }

        public Event(GameEvent e) {
            gameId = e.getGame().getId();
            title = e.getTitle();
            startsAt = e.getStartsAt();
            capacity = e.getCapacity();
            location = e.getLocation();
            notes = e.getNotes();
        }

        public Long getGameId() {
            return gameId;
        }

        public void setGameId(Long v) {
            gameId = v;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String v) {
            title = v;
        }

        public LocalDateTime getStartsAt() {
            return startsAt;
        }

        public void setStartsAt(LocalDateTime v) {
            startsAt = v;
        }

        public Integer getCapacity() {
            return capacity;
        }

        public void setCapacity(Integer v) {
            capacity = v;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String v) {
            location = v;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String v) {
            notes = v;
        }
    }

    public static class CategoryForm {
        @NotBlank(message = "Укажите название категории")
        @Size(max = 80, message = "Название категории: максимум 80 символов")
        private String name;
        public CategoryForm() {
        }

        public CategoryForm(Category c) {
            name = c.getName();
        }

        public String getName() {
            return name;
        }

        public void setName(String v) {
            name = v;
        }
    }
}
