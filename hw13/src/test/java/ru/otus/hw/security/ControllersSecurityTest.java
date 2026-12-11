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

import ru.otus.hw.config.SecurityConfig;
import ru.otus.hw.controllers.AuthorController;
import ru.otus.hw.controllers.BookController;
import ru.otus.hw.controllers.CommentController;
import ru.otus.hw.controllers.GenreController;
import ru.otus.hw.controllers.LoginController;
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
@Import(SecurityConfig.class)
@DisplayName("Защищённость контроллеров (URL-авторизация)")
class ControllersSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private BookService bookService;
    @MockitoBean private AuthorService authorService;
    @MockitoBean private GenreService genreService;
    @MockitoBean private CommentService commentService;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    // =====================================================================
    // 1. ПУБЛИЧНЫЙ /login
    // =====================================================================

    @Test
    @DisplayName("GET /login доступен без аутентификации")
    void loginPageIsPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    // =====================================================================
    // 2. АНОНИМ → редирект на /login
    // =====================================================================

    @ParameterizedTest(name = "GET {0} без аутентификации → редирект на /login")
    @ValueSource(strings = {
            "/books", "/books/1", "/books/new", "/books/1/edit", "/books/1/delete",
            "/authors", "/genres",
            "/books/1/comments"
    })
    void anonymousGetRedirectsToLogin(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @ParameterizedTest(name = "POST {0} без аутентификации → редирект на /login")
    @ValueSource(strings = {
            "/books", "/books/1",
            "/books/1/delete",
            "/authors", "/genres",
            "/books/1/comments"
    })
    void anonymousPostRedirectsToLogin(String url) throws Exception {
        mockMvc.perform(post(url).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // =====================================================================
    // 3. USER — просмотр разрешён
    // =====================================================================

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER может открыть список книг")
    void userCanViewBooks() throws Exception {
        when(bookService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER может открыть список авторов")
    void userCanViewAuthors() throws Exception {
        when(authorService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/authors"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER может открыть список жанров")
    void userCanViewGenres() throws Exception {
        when(genreService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/genres"))
                .andExpect(status().isOk());
    }

    // =====================================================================
    // 4. USER — изменение ЗАПРЕЩЕНО (403)
    // =====================================================================

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER не может открыть форму создания книги")
    void userCannotOpenCreateForm() throws Exception {
        mockMvc.perform(get("/books/new"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER не может создать книгу")
    void userCannotCreateBook() throws Exception {
        mockMvc.perform(post("/books").with(csrf())
                        .param("title", "X")
                        .param("authorId", "a1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("USER не может удалить книгу")
    void userCannotDeleteBook() throws Exception {
        mockMvc.perform(post("/books/1/delete").with(csrf()))
                .andExpect(status().isForbidden());
    }

    // =====================================================================
    // 5. ADMIN — всё разрешено
    // =====================================================================

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("ADMIN может открыть список книг")
    void adminCanViewBooks() throws Exception {
        when(bookService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("ADMIN может открыть форму создания книги")
    void adminCanOpenCreateForm() throws Exception {
        when(authorService.findAll()).thenReturn(List.of());
        when(genreService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/books/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("ADMIN может удалить книгу")
    void adminCanDeleteBook() throws Exception {
        mockMvc.perform(post("/books/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    // =====================================================================
    // 6. LOGOUT
    // =====================================================================

    @Test
    @WithMockUser(username = "user", roles = "USER")
    @DisplayName("POST /logout с аутентификацией → /login?logout")
    void logoutWorks() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}