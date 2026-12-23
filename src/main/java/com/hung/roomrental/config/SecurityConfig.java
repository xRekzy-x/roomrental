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
/*Cho phép đi qua không cần login: Trang login.html, CSS/JS, Webhook SePay (/api/payments/sepay-webhook), Ping (/api/ping), và API đồng bộ (/api/sync/** — hoặc bạn có thể thêm header API key riêng cho sync).

Yêu cầu quyền ADMIN: Toàn bộ các trang quản trị (index.html, utility-bills.html, payments.html,...) và các API /api/** còn lại. */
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
                    .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

            return User.builder()
                    .username(acc.getUsername())
                    .password(acc.getPassword())
                    .roles(acc.getRole().name()) // ADMIN hoặc RENTER
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Tắt CSRF để các lệnh fetch POST/PUT/DELETE từ app.js và SePay webhook hoạt động bình thường
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Tài nguyên public & Webhook bên thứ 3
                .requestMatchers("/login.html", "/css/**", "/js/**").permitAll()
                .requestMatchers("/api/ping", "/actuator/health", "/api/payments/sepay-webhook", "/api/sync/**").permitAll()
                // Các trang quản lý và API chỉ dành cho ADMIN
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
            // Nếu gọi API khi hết phiên đăng nhập thì trả về 401 thay vì redirect HTML
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    (req, res, authEx) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập hoặc hết phiên"),
                    req -> req.getRequestURI().startsWith("/api/")
                )
            );

        return http.build();
    }
}