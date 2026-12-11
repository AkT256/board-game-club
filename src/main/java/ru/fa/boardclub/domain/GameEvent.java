package ru.fa.boardclub.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_events")
public class GameEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private BoardGame game;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;
    @Column(nullable = false)
    private int capacity;
    @Column(nullable = false, length = 150)
    private String location;
    @Column(nullable = false, length = 1000)
    private String notes;
    @Column(nullable = false)
    private boolean cancelled;
    protected GameEvent() {
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        cancelled = true;
    }

    public boolean isCompleted(LocalDateTime now) {
        return !cancelled && !startsAt.plusMinutes(game.getDurationMinutes()).isAfter(now);
    }

    public String statusLabel(LocalDateTime now) {
        if (cancelled) {
            return "Отменена";
        }
        if (startsAt.isAfter(now)) {
            return "Запланирована";
        }
        return isCompleted(now) ? "Завершена" : "Идёт";
    }

    public GameEvent(BoardGame game, String title, LocalDateTime startsAt, int capacity, String location, String notes) {
        update(game, title, startsAt, capacity, location, notes);
    }

    public void update(BoardGame game, String title, LocalDateTime startsAt, int capacity, String location, String notes) {
        this.game = game;
        this.title = title;
        this.startsAt = startsAt;
        this.capacity = capacity;
        this.location = location;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public BoardGame getGame() {
        return game;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getLocation() {
        return location;
    }

    public String getNotes() {
        return notes;
    }
}
