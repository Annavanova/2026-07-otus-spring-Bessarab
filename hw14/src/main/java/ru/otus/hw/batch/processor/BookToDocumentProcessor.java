package ru.otus.hw.batch.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import ru.otus.hw.batch.document.AuthorDocument;
import ru.otus.hw.batch.document.BookDocument;
import ru.otus.hw.batch.document.GenreDocument;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.List;

@Component
public class BookToDocumentProcessor implements ItemProcessor<Book, BookDocument> {

    @Override
    public BookDocument process(Book book) {
        var doc = new BookDocument();
        doc.setId(String.valueOf(book.getId()));
        doc.setTitle(book.getTitle());

        var authorRef = new AuthorDocument();
        authorRef.setId(String.valueOf(book.getAuthor().getId()));
        authorRef.setFullName(book.getAuthor().getFullName());
        doc.setAuthor(authorRef);

        List<GenreDocument> genreRefs = book.getGenres().stream()
                .map(this::toGenreRef)
                .toList();
        doc.setGenres(genreRefs);

        return doc;
    }

    private GenreDocument toGenreRef(Genre genre) {
        var ref = new GenreDocument();
        ref.setId(String.valueOf(genre.getId()));
        ref.setName(genre.getName());
        return ref;
    }
}
