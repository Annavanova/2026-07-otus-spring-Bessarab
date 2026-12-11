package ru.otus.hw.batch.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import ru.otus.hw.batch.document.GenreDocument;
import ru.otus.hw.models.Genre;

@Component
public class GenreToDocumentProcessor implements ItemProcessor<Genre, GenreDocument> {

    @Override
    public GenreDocument process(Genre genre) {
        return new GenreDocument(
                String.valueOf(genre.getId()),
                genre.getName()
        );
    }
}
