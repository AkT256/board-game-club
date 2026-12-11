package ru.fa.boardclub.web;

import ru.fa.boardclub.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/manage")
public class ManageController {
    private final CatalogService catalog;
    private final EventService events;

    public ManageController(CatalogService catalog, EventService events) {
        this.catalog = catalog;
        this.events = events;
    }

    @GetMapping("/games/new")
    public String newGame(Model m) {
        m.addAttribute("form", new Forms.Game());
        return gameForm(null, m);
    }

    @GetMapping("/games/{id}/edit")
    public String editGame(@PathVariable Long id, Model m) {
        m.addAttribute("form", new Forms.Game(catalog.game(id)));
        return gameForm(id, m);
    }

    @PostMapping("/games/save")
    public String saveGame(@RequestParam(required = false) Long id, @Valid @ModelAttribute("form") Forms.Game form, BindingResult errors, Model m, RedirectAttributes f) {
        if (!errors.hasErrors()) try {
            catalog.saveGame(id, form);
            f.addFlashAttribute("success", "Игра сохранена.");
            return "redirect:/games";
        } catch (DomainException ex) {
            errors.reject("business", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            errors.reject("conflict", "Не удалось сохранить игру. Проверьте связанные данные.");
        }
        return gameForm(id, m);
    }

    private String gameForm(Long id, Model m) {
        m.addAttribute("id", id);
        m.addAttribute("categories", catalog.categories());
        return "game-form";
    }

    @PostMapping("/games/{id}/delete")
    public String deleteGame(@PathVariable Long id, RedirectAttributes f) {
        try {
            catalog.deleteGame(id);
            f.addFlashAttribute("success", "Игра удалена.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            f.addFlashAttribute("error", "Игра связана с другими записями.");
        }
        return "redirect:/games";
    }

    @GetMapping("/events/new")
    public String newEvent(Model m) {
        m.addAttribute("form", new Forms.Event());
        return eventForm(null, m);
    }

    @GetMapping("/events/{id}/edit")
    public String editEvent(@PathVariable Long id, Model m, RedirectAttributes f) {
        var event = events.event(id);
        if (event.isCancelled() || !event.getStartsAt().isAfter(events.now())) {
            f.addFlashAttribute("error", "Эту встречу нельзя редактировать.");
            return "redirect:/events";
        }
        m.addAttribute("form", new Forms.Event(event));
        return eventForm(id, m);
    }

    @PostMapping("/events/save")
    public String saveEvent(@RequestParam(required = false) Long id, @Valid @ModelAttribute("form") Forms.Event form, BindingResult errors, Model m, RedirectAttributes f) {
        if (!errors.hasErrors()) try {
            events.saveEvent(id, form);
            f.addFlashAttribute("success", "Встреча сохранена.");
            return "redirect:/events";
        } catch (DomainException ex) {
            errors.reject("business", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            errors.reject("conflict", "Не удалось сохранить встречу. Проверьте связанные данные.");
        }
        return eventForm(id, m);
    }

    private String eventForm(Long id, Model m) {
        m.addAttribute("id", id);
        m.addAttribute("games", catalog.list("", null, null, "name"));
        return "event-form";
    }

    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes f) {
        try {
            events.deleteEvent(id);
            f.addFlashAttribute("success", "Встреча и записи участников удалены.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            f.addFlashAttribute("error", "Не удалось удалить встречу.");
        }
        return "redirect:/events";
    }

    @PostMapping("/events/{id}/cancel")
    public String cancelEvent(@PathVariable Long id, RedirectAttributes f) {
        try {
            events.cancelEvent(id);
            f.addFlashAttribute("success", "Встреча отменена.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/events";
    }

    @GetMapping("/events/{id}/participants")
    public String participants(@PathVariable Long id, Model m) {
        m.addAttribute("event", events.event(id));
        m.addAttribute("participants", events.participants(id));
        m.addAttribute("now", events.now());
        return "participants";
    }

    @PostMapping("/events/{id}/participants/{bookingId}/remove")
    public String removeParticipant(@PathVariable Long id, @PathVariable Long bookingId, RedirectAttributes f) {
        try {
            events.removeParticipant(id, bookingId);
            f.addFlashAttribute("success", "Запись участника отменена.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manage/events/" + id + "/participants";
    }
}
