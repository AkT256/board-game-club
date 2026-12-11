package ru.fa.boardclub.service;

import ru.fa.boardclub.domain.*;
import ru.fa.boardclub.repo.*;
import ru.fa.boardclub.web.Forms;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AccountService {
    private final UserRepository users;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;

    public AccountService(UserRepository users, BookingRepository bookings, PasswordEncoder encoder) {
        this.users = users;
        this.bookings = bookings;
        this.encoder = encoder;
    }

    public static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public void register(Forms.Registration f) {
        String username = normalize(f.getUsername());
        if (users.existsByUsername(username)) {
            throw new DomainException("Этот логин уже занят.");
        }
        if (!Objects.equals(f.getPassword(), f.getConfirmation())) {
            throw new DomainException("Пароли не совпадают.");
        }
        if (f.getPassword().getBytes(StandardCharsets.UTF_8).length> 72) {
            throw new DomainException("Пароль слишком длинный в байтах. Используйте более короткий пароль.");
        }
        users.saveAndFlush(new UserAccount(username, encoder.encode(f.getPassword()), f.getFullName().trim(), f.getEmail().trim(), Role.USER));
    }

    @Transactional(readOnly = true)
    public UserAccount current(String name) {
        return users.findByUsername(normalize(name)).orElseThrow(() -> new DomainException("Учётная запись не найдена."));
    }

    @Transactional
    public void updateProfile(String name, Forms.Profile f) {
        users.lockByUsername(normalize(name)).orElseThrow(() -> new DomainException("Учётная запись не найдена.")).updateProfile(f.getFullName().trim(), f.getEmail().trim());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<UserAccount> list(String q) {
        String search = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return users.findAll(Sort.by("username")).stream().filter(u -> (u.getUsername() + " " + u.getFullName() + " " + u.getEmail()).toLowerCase(Locale.ROOT).contains(search)).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void changeRole(Long id, Role role, String actor) {
        UserAccount u = users.lockById(id).orElseThrow(() -> new DomainException("Пользователь не найден."));
        if (u.getUsername().equals(actor) || u.getUsername().equals("admin")) {
            throw new DomainException("Нельзя изменить собственную роль или роль основного администратора.");
        }
        u.setRole(role);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id, String actor) {
        UserAccount u = users.lockById(id).orElseThrow(() -> new DomainException("Пользователь не найден."));
        if (u.getUsername().equals(actor) || u.getUsername().equals("admin")) {
            throw new DomainException("Нельзя удалить собственную учётную запись или основного администратора.");
        }
        if (bookings.existsByUserId(id)) {
            throw new DomainException("Удаление невозможно: у пользователя есть записи на встречи.");
        }
        users.delete(u);
        users.flush();
    }
}
