package ru.otus.hw.batch.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.otus.hw.models.Author;

@Configuration
public class AuthorReaderConfig {

    @Bean
    public JpaPagingItemReader<Author> authorReader(EntityManagerFactory entityManagerFactory) {
        return new JpaPagingItemReaderBuilder<Author>()
                .name("authorReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT a FROM Author a ORDER BY a.id")
                .pageSize(100)
                .build();
    }
}
