package ru.fa.boardclub.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "board_games")
public class BoardGame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String title;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Column(name = "min_players", nullable = false)
    private int minPlayers;
    @Column(name = "max_players", nullable = false)
    private int maxPlayers;
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;
    @Column(nullable = false, length = 2000)
    private String description;
    protected BoardGame() {
    }

    public BoardGame(String title, Category category, int minPlayers, int maxPlayers, int durationMinutes, String description) {
        update(title, category, minPlayers, maxPlayers, durationMinutes, description);
    }

    public void update(String title, Category category, int minPlayers, int maxPlayers, int durationMinutes, String description) {
        this.title = title;
        this.category = category;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.durationMinutes = durationMinutes;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Category getCategory() {
        return category;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getDescription() {
        return description;
    }
}
