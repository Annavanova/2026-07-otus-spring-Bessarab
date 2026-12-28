package ru.otus.hw.batch.config;

import org.springframework.batch.item.data.MongoItemWriter;
import org.springframework.batch.item.data.builder.MongoItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import ru.otus.hw.batch.document.AuthorDocument;

@Configuration
public class AuthorWriterConfig {

    @Bean
    public MongoItemWriter<AuthorDocument> authorWriter(MongoTemplate mongoTemplate) {
        return new MongoItemWriterBuilder<AuthorDocument>()
                .template(mongoTemplate)
                .collection("authors")
                .build();
    }
}
