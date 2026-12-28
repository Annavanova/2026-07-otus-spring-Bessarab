package ru.otus.hw.batch.config;

import org.springframework.batch.item.data.MongoItemWriter;
import org.springframework.batch.item.data.builder.MongoItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import ru.otus.hw.batch.document.BookDocument;

@Configuration
public class BookWriterConfig {

    @Bean
    public MongoItemWriter<BookDocument> bookWriter(MongoTemplate mongoTemplate) {
        return new MongoItemWriterBuilder<BookDocument>()
                .template(mongoTemplate)
                .collection("books")
                .build();
    }
}