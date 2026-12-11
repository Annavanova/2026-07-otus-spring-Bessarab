package ru.otus.hw.batch.config;


import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import ru.otus.hw.batch.document.AuthorDocument;
import ru.otus.hw.batch.document.BookDocument;
import ru.otus.hw.batch.document.GenreDocument;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

@Configuration
public class BatchJobConfig {

    @Bean
    public Job migrateBooksJob(JobRepository jobRepository,
                               Step migrateAuthorsStep,
                               Step migrateGenresStep,
                               Step migrateBooksStep) {
        return new JobBuilder("migrateBooksJob", jobRepository)
                .start(migrateAuthorsStep)    // 1. авторы
                .next(migrateGenresStep)      // 2. жанры
                .next(migrateBooksStep)       // 3. книги (ссылаются на уже сохранённых)
                .build();
    }

    @Bean
    public Step migrateAuthorsStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   ItemReader<Author> authorReader,
                                   ItemProcessor<Author, AuthorDocument> authorProcessor,
                                   ItemWriter<AuthorDocument> authorWriter) {
        return new StepBuilder("migrateAuthorsStep", jobRepository)
                .<Author, AuthorDocument>chunk(100, transactionManager)
                .reader(authorReader)
                .processor(authorProcessor)
                .writer(authorWriter)
                .build();
    }

    @Bean
    public Step migrateGenresStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager,
                                  ItemReader<Genre> genreReader,
                                  ItemProcessor<Genre, GenreDocument> genreProcessor,
                                  ItemWriter<GenreDocument> genreWriter) {
        return new StepBuilder("migrateGenresStep", jobRepository)
                .<Genre, GenreDocument>chunk(100, transactionManager)
                .reader(genreReader)
                .processor(genreProcessor)
                .writer(genreWriter)
                .build();
    }

    @Bean
    public Step migrateBooksStep(JobRepository jobRepository,
                                 PlatformTransactionManager transactionManager,
                                 ItemReader<Book> bookReader,
                                 ItemProcessor<Book, BookDocument> bookProcessor,
                                 ItemWriter<BookDocument> bookWriter) {
        return new StepBuilder("migrateBooksStep", jobRepository)
                .<Book, BookDocument>chunk(100, transactionManager)
                .reader(bookReader)
                .processor(bookProcessor)
                .writer(bookWriter)
                .build();
    }
}