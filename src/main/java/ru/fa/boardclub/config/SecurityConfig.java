package ru.fa.boardclub.config;

import ru.fa.boardclub.repo.UserRepository;
import ru.fa.boardclub.service.AccountService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    Clock clubClock(@Value("${club.zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return name -> users.findByUsername(AccountService.normalize(name))
                .map(u -> User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles(u.getRole().name()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository users) throws Exception {
        http.authorizeHttpRequests(a -> a.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/login", "/register", "/css/**", "/js/**", "/webjars/**", "/favicon.ico").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/manage/**").hasAnyRole("ORGANIZER", "ADMIN")
                .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/games", true).permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?logout"))
                .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives("default-src 'self'; style-src 'self'; img-src 'self' data:; script-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'")))
                .addFilterAfter(new RoleRefreshFilter(users), AnonymousAuthenticationFilter.class);
        return http.build();
    }
    // Проверка прав при каждом запросе после изменения роли или удаления аккаунта.
    private static class RoleRefreshFilter extends OncePerRequestFilter {
        private final UserRepository users;
        RoleRefreshFilter(UserRepository users) {
            this.users = users;
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            String path = request.getServletPath();
            return path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/webjars/");
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
            Authentication a = SecurityContextHolder.getContext().getAuthentication();
            if (a != null && a.isAuthenticated() && a.getPrincipal() instanceof UserDetails) {
                boolean valid = users.findByUsername(a.getName()).map(u -> a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_" + u.getRole().name()))).orElse(false);
                if (!valid) {
                    new SecurityContextLogoutHandler().logout(req, res, a);
                    res.sendRedirect(req.getContextPath() + "/login?changed");
                    return;
                }
            }
            chain.doFilter(req, res);
        }
    }
}
