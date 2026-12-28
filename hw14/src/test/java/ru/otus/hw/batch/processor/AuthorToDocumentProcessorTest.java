package ru.otus.hw.batch.processor;

import org.junit.jupiter.api.Test;
import ru.otus.hw.batch.document.AuthorDocument;
import ru.otus.hw.models.Author;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorToDocumentProcessorTest {

    private final AuthorToDocumentProcessor processor = new AuthorToDocumentProcessor();

    @Test
    void mapsAuthorToDocument() {
        var author = new Author(42L, "Лев Толстой");

        AuthorDocument doc = processor.process(author);

        assertThat(doc).isNotNull();
        assertThat(doc.getId()).isEqualTo("42");
        assertThat(doc.getFullName()).isEqualTo("Лев Толстой");
    }
}