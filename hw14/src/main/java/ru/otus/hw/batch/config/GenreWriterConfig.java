package ru.otus.hw.batch.config;

import org.springframework.batch.item.data.MongoItemWriter;
import org.springframework.batch.item.data.builder.MongoItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import ru.otus.hw.batch.document.GenreDocument;

@Configuration
public class GenreWriterConfig {

    @Bean
    public MongoItemWriter<GenreDocument> genreWriter(MongoTemplate mongoTemplate) {
        return new MongoItemWriterBuilder<GenreDocument>()
                .template(mongoTemplate)
                .collection("genres")
                .build();
    }
}