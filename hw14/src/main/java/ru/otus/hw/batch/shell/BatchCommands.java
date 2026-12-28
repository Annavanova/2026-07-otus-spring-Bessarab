package ru.otus.hw.batch.shell;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

@ShellComponent
@RequiredArgsConstructor
public class BatchCommands {

    private final JobLauncher jobLauncher;
    private final Job migrateBooksJob;
    private final JobOperator jobOperator;
    private final JobExplorer jobExplorer;

    @ShellMethod(value = "Запустить миграцию книг из H2 в MongoDB", key = "migrate")
    public String migrate() throws Exception {
        var params = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncher.run(migrateBooksJob, params);

        return "Job started: id=%d, status=%s".formatted(
                execution.getId(), execution.getStatus());
    }

    @ShellMethod(value = "Перезапустить упавший job по execution id", key = "restart")
    public String restart(@ShellOption(help = "Execution ID из migrate или list") long executionId)
            throws Exception {
        Long newExecutionId = jobOperator.restart(executionId);
        return "Restarted as execution " + newExecutionId;
    }

    @ShellMethod(value = "Показать все запуски job", key = "list")
    public String list() {
        var sb = new StringBuilder();
        jobExplorer.getJobNames().forEach(name -> {
            jobExplorer.findRunningJobExecutions(name).forEach(exec ->
                    sb.append("running: ").append(exec.getId())
                            .append(" status=").append(exec.getStatus()).append("\n"));
            jobExplorer.getJobInstances(name, 0, 10).forEach(instance ->
                    jobExplorer.getJobExecutions(instance).forEach(exec ->
                            sb.append("execution: ").append(exec.getId())
                                    .append(" status=").append(exec.getStatus())
                                    .append(" params=").append(exec.getJobParameters())
                                    .append("\n")));
        });
        return sb.isEmpty() ? "Нет запусков" : sb.toString();
    }
}
