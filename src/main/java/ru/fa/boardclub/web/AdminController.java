package ru.fa.boardclub.web;

import ru.fa.boardclub.domain.Role;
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
@RequestMapping("/admin")
public class AdminController {
    private final AccountService accounts;
    private final CatalogService catalog;
    private final StatisticsService stats;

    public AdminController(AccountService accounts, CatalogService catalog, StatisticsService stats) {
        this.accounts = accounts;
        this.catalog = catalog;
        this.stats = stats;
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String q, Model m) {
        m.addAttribute("users", accounts.list(q));
        m.addAttribute("q", q);
        m.addAttribute("roles", Role.values());
        return "users";
    }

    @PostMapping("/users/{id}/role")
    public String role(@PathVariable Long id, @RequestParam Role role, Principal p, RedirectAttributes f) {
        try {
            accounts.changeRole(id, role, p.getName());
            f.addFlashAttribute("success", "Роль обновлена. Пользователю потребуется войти повторно.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Principal p, RedirectAttributes f) {
        try {
            accounts.delete(id, p.getName());
            f.addFlashAttribute("success", "Пользователь удалён.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            f.addFlashAttribute("error", "У пользователя есть связанные записи.");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String categories(Model m) {
        m.addAttribute("categories", catalog.categories());
        m.addAttribute("form", new Forms.CategoryForm());
        return "categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategory(@PathVariable Long id, Model m) {
        m.addAttribute("form", new Forms.CategoryForm(catalog.category(id)));
        m.addAttribute("id", id);
        m.addAttribute("categories", catalog.categories());
        return "categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam(required = false) Long id, @Valid @ModelAttribute("form") Forms.CategoryForm form, BindingResult errors, Model m, RedirectAttributes f) {
        if (!errors.hasErrors()) try {
            catalog.saveCategory(id, form);
            f.addFlashAttribute("success", "Категория сохранена.");
            return "redirect:/admin/categories";
        } catch (DomainException ex) {
            errors.reject("business", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            errors.reject("conflict", "Такая категория уже существует.");
        }
        m.addAttribute("id", id);
        m.addAttribute("categories", catalog.categories());
        return "categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes f) {
        try {
            catalog.deleteCategory(id);
            f.addFlashAttribute("success", "Категория удалена.");
        } catch (DomainException ex) {
            f.addFlashAttribute("error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            f.addFlashAttribute("error", "Категория используется в каталоге.");
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/statistics")
    public String statistics(Model m) {
        m.addAttribute("stats", stats.summary());
        return "statistics";
    }
}
