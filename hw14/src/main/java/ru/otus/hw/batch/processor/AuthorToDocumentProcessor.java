package ru.otus.hw.batch.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import ru.otus.hw.batch.document.AuthorDocument;
import ru.otus.hw.models.Author;

@Component
public class AuthorToDocumentProcessor implements ItemProcessor<Author, AuthorDocument> {

    @Override
    public AuthorDocument process(Author author) {
        return new AuthorDocument(
                String.valueOf(author.getId()),
                author.getFullName()
        );
    }
}