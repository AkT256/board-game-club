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
public class PublicController {
    private final AccountService accounts;

    public PublicController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model m) {
        m.addAttribute("form", new Forms.Registration());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") Forms.Registration form, BindingResult errors, RedirectAttributes flash) {
        if (!errors.hasErrors()) try {
            accounts.register(form);
            flash.addFlashAttribute("success", "Регистрация завершена. Войдите в систему.");
            return "redirect:/login";
        } catch (DomainException ex) {
            errors.reject("business", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            errors.reject("conflict", "Логин уже занят. Выберите другой.");
        }
        return "register";
    }
}
