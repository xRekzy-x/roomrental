package com.hung.roomrental.config;

import com.hung.roomrental.entity.Account;
import com.hung.roomrental.repository.AccountRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
/*Cho phÃ©p Ä‘i qua khÃ´ng cáº§n login: Trang login.html, CSS/JS, Webhook SePay (/api/payments/sepay-webhook), Ping (/api/ping), vÃ  API Ä‘á»“ng bá»™ (/api/sync/** â€” hoáº·c báº¡n cÃ³ thá»ƒ thÃªm header API key riÃªng cho sync).

YÃªu cáº§u quyá»n ADMIN: ToÃ n bá»™ cÃ¡c trang quáº£n trá»‹ (index.html, utility-bills.html, payments.html,...) vÃ  cÃ¡c API /api/** cÃ²n láº¡i. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(AccountRepository accountRepo) {
        return username -> {
            Account acc = accountRepo.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("KhÃ´ng tÃ¬m tháº¥y tÃ i khoáº£n: " + username));

            return User.builder()
                    .username(acc.getUsername())
                    .password(acc.getPassword())
                    .roles(acc.getRole().name()) // ADMIN hoáº·c RENTER
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Táº¯t CSRF Ä‘á»ƒ cÃ¡c lá»‡nh fetch POST/PUT/DELETE tá»« app.js vÃ  SePay webhook hoáº¡t Ä‘á»™ng bÃ¬nh thÆ°á»ng
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // TÃ i nguyÃªn public & Webhook bÃªn thá»© 3
                .requestMatchers("/login.html", "/css/**", "/js/**").permitAll()
                .requestMatchers("/api/ping", "/api/payments/sepay-webhook", "/api/sync/**").permitAll()
                // CÃ¡c trang quáº£n lÃ½ vÃ  API chá»‰ dÃ nh cho ADMIN
                .anyRequest().hasRole("ADMIN")
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/api/auth/login")
                .defaultSuccessUrl("/index.html", true)
                .failureUrl("/login.html?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessUrl("/login.html?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            // Náº¿u gá»i API khi háº¿t phiÃªn Ä‘Äƒng nháº­p thÃ¬ tráº£ vá» 401 thay vÃ¬ redirect HTML
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    (req, res, authEx) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ChÆ°a Ä‘Äƒng nháº­p hoáº·c háº¿t phiÃªn"),
                    req -> req.getRequestURI().startsWith("/api/")
                )
            );

        return http.build();
    }
}