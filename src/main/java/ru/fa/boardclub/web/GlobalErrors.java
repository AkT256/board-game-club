package ru.fa.boardclub.web;

import ru.fa.boardclub.service.DomainException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalErrors {
    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String domain(DomainException e, Model m) {
        m.addAttribute("status", 404);
        m.addAttribute("detail", e.getMessage());
        return "error";
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(Model m) {
        m.addAttribute("status", 409);
        m.addAttribute("detail", "Операция конфликтует с существующими данными. Обновите страницу и повторите попытку.");
        return "error";
    }
}
