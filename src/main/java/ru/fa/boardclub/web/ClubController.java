package ru.fa.boardclub.web;

import ru.fa.boardclub.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;
import java.security.Principal;

@Controller
public class ClubController {
    private final CatalogService catalog;
    private final EventService events;
    private final AccountService accounts;

    public ClubController(CatalogService catalog, EventService events, AccountService accounts) {
        this.catalog = catalog;
        this.events = events;
        this.accounts = accounts;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/games";
    }

    @GetMapping("/games")
    public String games(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Long category, @RequestParam(required = false) Integer players, @RequestParam(defaultValue = "name") String sort, Model m) {
        m.addAttribute("games", catalog.list(q, category, players, sort));
        m.addAttribute("categories", catalog.categories());
        m.addAttribute("q", q);
        m.addAttribute("category", category);
        m.addAttribute("players", players);
        m.addAttribute("sort", sort);
        return "games";
    }

    @GetMapping("/events")
    public String events(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "all") String status, @RequestParam(defaultValue = "date") String sort, Principal p, Model m) {
        m.addAttribute("rows", events.list(p.getName(), q, status, sort));
        m.addAttribute("q", q);
        m.addAttribute("status", status);
        m.addAttribute("sort", sort);
        return "events";
    }

    @PostMapping("/events/{id}/join")
    public String join(@PathVariable Long id, Principal p, RedirectAttributes f) {
        try {
            events.join(id, p.getName());
            f.addFlashAttribute("success", "Вы записаны на встречу.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            f.addFlashAttribute("error", "Не удалось сохранить запись. Возможно, вы уже записаны.");
        }
        return "redirect:/events";
    }

    @PostMapping("/events/{id}/cancel")
    public String cancel(@PathVariable Long id, @RequestParam(defaultValue = "bookings") String source, @RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "all") String status, @RequestParam(defaultValue = "date") String sort, Principal p, RedirectAttributes f) {
        try {
            events.cancel(id, p.getName());
            f.addFlashAttribute("success", "Запись отменена.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        }
        if ("events".equals(source)) {
            f.addAttribute("q", q);
            f.addAttribute("status", status);
            f.addAttribute("sort", sort);
            return "redirect:/events";
        }
        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String bookings(Principal p, Model m) {
        m.addAttribute("bookings", events.mine(p.getName()));
        m.addAttribute("now", events.now());
        return "bookings";
    }

    @GetMapping("/profile")
    public String profile(Principal p, Model m) {
        var u = accounts.current(p.getName());
        m.addAttribute("account", u);
        m.addAttribute("form", new Forms.Profile(u));
        return "profile";
    }

    @PostMapping("/profile")
    public String profile(@Valid @ModelAttribute("form") Forms.Profile form, BindingResult errors, Principal p, Model m, RedirectAttributes f) {
        if (errors.hasErrors()) {
            m.addAttribute("account", accounts.current(p.getName()));
            return "profile";
        }
        accounts.updateProfile(p.getName(), form);
        f.addFlashAttribute("success", "Профиль обновлён.");
        return "redirect:/profile";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
