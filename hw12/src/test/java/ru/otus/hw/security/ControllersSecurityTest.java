package ru.otus.hw.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.otus.hw.controllers.AuthorController;
import ru.otus.hw.controllers.BookController;
import ru.otus.hw.controllers.CommentController;
import ru.otus.hw.controllers.GenreController;
import ru.otus.hw.controllers.LoginController;
import ru.otus.hw.security.CustomUserDetailsService;
import ru.otus.hw.services.AuthorService;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.CommentService;
import ru.otus.hw.services.GenreService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        BookController.class,
        AuthorController.class,
        GenreController.class,
        CommentController.class,
        LoginController.class
})
@Import(CustomUserDetailsService.class)   // ← КЛЮЧЕВОЕ: подключаем Spring Security к MockMvc
@DisplayName("Защищённость контроллеров (Spring Security)")
class ControllersSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    // --- Моки сервисов, чтобы контекст поднялся ---
    @MockitoBean private BookService bookService;
    @MockitoBean private AuthorService authorService;
    @MockitoBean private GenreService genreService;
    @MockitoBean private CommentService commentService;

    // SecurityConfig подтягивает CustomUserDetailsService — нужен мок
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    // =====================================================================
    // 1. ПУБЛИЧНЫЕ РЕСУРСЫ
    // =====================================================================

    @Test
    @DisplayName("GET /login доступен без аутентификации")
    void loginPageIsPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // =====================================================================
    // 2. ЗАЩИЩЁННЫЕ GET — без логина редирект на /login
    // =====================================================================

    @ParameterizedTest(name = "GET {0} без аутентификации → редирект на /login")
    @ValueSource(strings = {
            "/books",
            "/books/new",
            "/books/b1",
            "/books/b1/edit",
            "/books/b1/delete",
            "/books/b1/comments",
            "/authors",
            "/authors/new",
            "/authors/a1",
            "/authors/a1/edit",
            "/authors/a1/delete",
            "/genres",
            "/genres/new",
            "/genres/g1",
            "/genres/g1/edit",
            "/genres/g1/delete"
    })
    void protectedGetEndpointsRedirectToLogin(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // =====================================================================
    // 3. ЗАЩИЩЁННЫЕ POST — без логина редирект на /login
    // =====================================================================

    @ParameterizedTest(name = "POST {0} без аутентификации → редирект на /login")
    @ValueSource(strings = {
            "/books",
            "/books/b1",
            "/books/b1/delete",
            "/authors",
            "/authors/a1",
            "/authors/a1/delete",
            "/genres",
            "/genres/g1",
            "/genres/g1/delete",
            "/books/b1/comments"
    })
    void protectedPostEndpointsRedirectToLogin(String url) throws Exception {
        mockMvc.perform(post(url).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // =====================================================================
    // 4. АУТЕНТИФИЦИРОВАННЫЙ ПОЛЬЗОВАТЕЛЬ — доступ разрешён
    // =====================================================================

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("GET /books доступен аутентифицированному пользователю")
    void booksListAllowedForAuthenticatedUser() throws Exception {
        when(bookService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("GET /authors доступен аутентифицированному пользователю")
    void authorsListAllowedForAuthenticatedUser() throws Exception {
        when(authorService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/authors"))
                .andExpect(status().isOk())
                .andExpect(view().name("authors/list"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("GET /genres доступен аутентифицированному пользователю")
    void genresListAllowedForAuthenticatedUser() throws Exception {
        when(genreService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/genres"))
                .andExpect(status().isOk())
                .andExpect(view().name("genres/list"));
    }

    // =====================================================================
    // 5. LOGOUT
    // =====================================================================

    @Test
    @DisplayName("POST /logout без аутентификации → редирект на /login")
    void logoutRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("POST /logout с аутентификацией → редирект на /login?logout")
    void logoutWorksForAuthenticatedUser() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}