package ru.otus.hw.batch.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.otus.hw.models.Book;

@Configuration
public class BookReaderConfig {

    @Bean
    public JpaPagingItemReader<Book> bookReader(EntityManagerFactory entityManagerFactory) {
        return new JpaPagingItemReaderBuilder<Book>()
                .name("bookReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT DISTINCT b FROM Book b " +
                        "JOIN FETCH b.author " +
                        "LEFT JOIN FETCH b.genres " +
                        "ORDER BY b.id")
                .pageSize(100)
                .build();
    }
}