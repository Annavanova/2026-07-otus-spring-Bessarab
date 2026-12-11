package ru.otus.hw.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. Публичные страницы (логин, ошибки)
                        .requestMatchers("/login", "/error").permitAll()

                        // 2. Просмотр (GET) для USER и ADMIN
                        .requestMatchers(HttpMethod.GET,
                                "/books", "/books/*",
                                "/authors", "/authors/*",
                                "/genres", "/genres/*",
                                "/books/*/comments"
                        ).hasAnyRole("USER", "ADMIN")

                        // 3. Создание/редактирование (GET) — только ADMIN
                        .requestMatchers(HttpMethod.GET,
                                "/books/new", "/books/*/edit",
                                "/authors/new", "/authors/*/edit",
                                "/genres/new", "/genres/*/edit"
                        ).hasRole("ADMIN")

                        // 4. Создание/обновление (POST) — только ADMIN
                        .requestMatchers(HttpMethod.POST,
                                "/books", "/books/*",
                                "/authors", "/authors/*",
                                "/genres", "/genres/*"
                        ).hasRole("ADMIN")

                        // 5. Удаление (POST) — только ADMIN
                        .requestMatchers(HttpMethod.POST,
                                "/books/*/delete",
                                "/authors/*/delete",
                                "/genres/*/delete"
                        ).hasRole("ADMIN")

                        // 6. Всё остальное — только аутентифицированные (ЭТО ДОЛЖНО БЫТЬ В КОНЦЕ)
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/books", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
