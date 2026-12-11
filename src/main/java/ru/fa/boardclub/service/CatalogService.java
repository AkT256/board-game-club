package ru.fa.boardclub.service;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import ru.fa.boardclub.web.Forms;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.*;

@Service
public class CatalogService {
    private final GameRepository games;
    private final CategoryRepository categories;
    private final EventRepository events;

    public CatalogService(GameRepository games, CategoryRepository categories, EventRepository events) {
        this.games = games;
        this.categories = categories;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categories.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Category category(Long id) {
        return categories.findById(id).orElseThrow(() -> new DomainException("Категория не найдена."));
    }

    @Transactional(readOnly = true)
    public BoardGame game(Long id) {
        return games.findById(id).orElseThrow(() -> new DomainException("Игра не найдена."));
    }

    @Transactional(readOnly = true)
    public List<BoardGame> list(String q, Long category, Integer players, String sort) {
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        Comparator<BoardGame> name = Comparator.comparing(BoardGame::getTitle, String.CASE_INSENSITIVE_ORDER).thenComparing(BoardGame::getId);
        Comparator<BoardGame> order = switch (sort == null ? "" : sort) {
            case "name_desc" -> name.reversed();
            case "duration" -> Comparator.comparingInt(BoardGame::getDurationMinutes).thenComparing(name);
            case "players" -> Comparator.comparingInt(BoardGame::getMaxPlayers).thenComparing(name);
            default -> name;
        };
        return games.findAllByOrderByTitleAsc().stream().filter(g -> (g.getTitle() + " " + g.getCategory().getName() + " " + g.getDescription()).toLowerCase(Locale.ROOT).contains(term))
                .filter(g -> category == null || g.getCategory().getId().equals(category)).filter(g -> players == null || (players >= g.getMinPlayers() && players <= g.getMaxPlayers())).sorted(order).toList();
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void saveGame(Long id, Forms.Game f) {
        if (!f.isPlayerRangeValid()) {
            throw new DomainException("Проверьте диапазон числа игроков.");
        }
        Category c = category(f.getCategoryId());
        BoardGame g = id == null ? new BoardGame(f.getTitle().trim(), c, f.getMinPlayers(), f.getMaxPlayers(), f.getDurationMinutes(), f.getDescription().trim()) : game(id);
        g.update(f.getTitle().trim(), c, f.getMinPlayers(), f.getMaxPlayers(), f.getDurationMinutes(), f.getDescription().trim());
        games.saveAndFlush(g);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @Transactional
    public void deleteGame(Long id) {
        BoardGame g = game(id);
        if (events.existsByGameId(id)) {
            throw new DomainException("Сначала удалите связанные игровые встречи.");
        }
        games.delete(g);
        games.flush();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void saveCategory(Long id, Forms.CategoryForm f) {
        String name = f.getName().trim();
        if (id == null ? categories.existsByNameIgnoreCase(name) : categories.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DomainException("Такая категория уже существует.");
        }
        Category c = id == null ? new Category(name) : category(id);
        c.rename(name);
        categories.saveAndFlush(c);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteCategory(Long id) {
        Category c = category(id);
        if (games.existsByCategoryId(id)) {
            throw new DomainException("Категория используется в каталоге игр.");
        }
        categories.delete(c);
        categories.flush();
    }
}
