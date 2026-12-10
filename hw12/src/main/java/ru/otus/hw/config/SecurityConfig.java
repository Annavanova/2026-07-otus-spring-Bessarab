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
                        .requestMatchers("/login").permitAll()

                        // --- Просмотр (GET) доступен USER и ADMIN ---
                        .requestMatchers(HttpMethod.GET,
                                "/books", "/books/*",
                                "/authors", "/authors/*",
                                "/genres", "/genres/*",
                                "/books/*/comments"
                        ).hasAnyRole("USER", "ADMIN")

                        // --- Создание и редактирование — только ADMIN ---
                        .requestMatchers(HttpMethod.GET,
                                "/books/new", "/books/*/edit",
                                "/authors/new", "/authors/*/edit",
                                "/genres/new", "/genres/*/edit"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST,
                                "/books", "/books/*",
                                "/authors", "/authors/*",
                                "/genres", "/genres/*"
                        ).hasRole("ADMIN")

                        // --- Удаление — только ADMIN ---
                        .requestMatchers(HttpMethod.POST,
                                "/books/*/delete",
                                "/authors/*/delete",
                                "/genres/*/delete"
                        ).hasRole("ADMIN")

                        // --- Всё остальное требует хотя бы аутентификации ---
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