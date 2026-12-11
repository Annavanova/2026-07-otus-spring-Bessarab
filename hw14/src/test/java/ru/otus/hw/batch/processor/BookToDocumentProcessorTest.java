package ru.otus.hw.batch.processor;

import org.junit.jupiter.api.Test;
import ru.otus.hw.batch.document.BookDocument;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookToDocumentProcessorTest {

    private final BookToDocumentProcessor processor = new BookToDocumentProcessor();

    @Test
    void mapsBookWithAuthorAndGenres() {
        var author = new Author(1L, "Author_1");
        var g1 = new Genre(1L, "Genre_1");
        var g2 = new Genre(2L, "Genre_2");
        var book = new Book(1L, "BookTitle_1", author, List.of(g1, g2), List.of());

        BookDocument doc = processor.process(book);

        assertThat(doc.getId()).isEqualTo("1");
        assertThat(doc.getTitle()).isEqualTo("BookTitle_1");

        assertThat(doc.getAuthor()).isNotNull();
        assertThat(doc.getAuthor().getId()).isEqualTo("1");
        assertThat(doc.getAuthor().getFullName()).isEqualTo("Author_1");

        assertThat(doc.getGenres()).hasSize(2);
        assertThat(doc.getGenres())
                .extracting("id")
                .containsExactly("1", "2");
    }

    @Test
    void mapsBookWithoutGenres() {
        var author = new Author(1L, "Author_1");
        var book = new Book(1L, "Title", author, List.of(), List.of());

        BookDocument doc = processor.process(book);

        assertThat(doc.getGenres()).isEmpty();
    }
}