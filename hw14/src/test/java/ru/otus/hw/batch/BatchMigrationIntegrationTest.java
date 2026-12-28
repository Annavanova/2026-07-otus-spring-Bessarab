package ru.otus.hw.batch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import ru.otus.hw.batch.document.AuthorDocument;
import ru.otus.hw.batch.document.BookDocument;
import ru.otus.hw.batch.document.GenreDocument;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@SpringBatchTest
class BatchMigrationIntegrationTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private Job migrateBooksJob;

    @BeforeEach
    void setUp() {
        mongoTemplate.getDb().drop();
        jobRepositoryTestUtils.removeJobExecutions();
        jobLauncherTestUtils.setJob(migrateBooksJob);
    }

    @Test
    void migrateBooksJob_migratesAllEntities() throws Exception {
        var params = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(params);

        assertThat(execution.getStatus().isUnsuccessful()).isFalse();

        var authors = mongoTemplate.findAll(AuthorDocument.class);
        assertThat(authors).hasSize(3);
        assertThat(authors)
                .extracting(AuthorDocument::getFullName)
                .containsExactlyInAnyOrder("Author_1", "Author_2", "Author_3");

        var genres = mongoTemplate.findAll(GenreDocument.class);
        assertThat(genres).hasSize(6);

        var books = mongoTemplate.findAll(BookDocument.class);
        assertThat(books).hasSize(3);

        var book1 = books.stream()
                .filter(b -> b.getTitle().equals("BookTitle_1"))
                .findFirst()
                .orElseThrow();

        assertThat(book1.getAuthor()).isNotNull();
        assertThat(book1.getAuthor().getId()).isEqualTo("1");
        assertThat(book1.getGenres()).hasSize(2);
        assertThat(book1.getGenres())
                .extracting(GenreDocument::getId)
                .containsExactlyInAnyOrder("1", "2");
    }

    @Test
    void migrateBooksJob_migratesInCorrectOrder() throws Exception {
        var params = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(params);

        var stepNames = execution.getStepExecutions().stream()
                .map(se -> se.getStepName())
                .toList();
        assertThat(stepNames)
                .containsExactly("migrateAuthorsStep", "migrateGenresStep", "migrateBooksStep");

        execution.getStepExecutions().forEach(se ->
                assertThat(se.getStatus().isUnsuccessful()).isFalse()
        );

        var books = mongoTemplate.findAll(BookDocument.class);
        for (BookDocument book : books) {
            var author = mongoTemplate.findById(book.getAuthor().getId(), AuthorDocument.class);
            assertThat(author)
                    .as("Author %s for book %s must exist", book.getAuthor().getId(), book.getTitle())
                    .isNotNull();
        }
    }
}