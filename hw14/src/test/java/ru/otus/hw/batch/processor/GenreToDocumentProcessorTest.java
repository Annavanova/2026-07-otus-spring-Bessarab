package ru.otus.hw.batch.processor;

import org.junit.jupiter.api.Test;
import ru.otus.hw.batch.document.GenreDocument;
import ru.otus.hw.models.Genre;

import static org.assertj.core.api.Assertions.assertThat;

class GenreToDocumentProcessorTest {

    private final GenreToDocumentProcessor processor = new GenreToDocumentProcessor();

    @Test
    void mapsGenreToDocument() {
        var genre = new Genre(7L, "Роман");

        GenreDocument doc = processor.process(genre);

        assertThat(doc.getId()).isEqualTo("7");
        assertThat(doc.getName()).isEqualTo("Роман");
    }
}