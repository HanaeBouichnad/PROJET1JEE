package org.sid.statementservice.batch;

import org.sid.statementservice.dtos.AccountStatementDataDTO;
import org.sid.statementservice.entities.Statement;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class MonthlyStatementJobConfig {

    @Bean
    public Job monthlyStatementJob(JobRepository jobRepository, Step monthlyStatementStep) {
        return new JobBuilder("monthlyStatementJob", jobRepository)
                .start(monthlyStatementStep)
                .build();
    }

    @Bean
    public Step monthlyStatementStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager,
                                      StatementItemReader reader,
                                      StatementItemProcessor processor,
                                      StatementItemWriter writer) {
        return new StepBuilder("monthlyStatementStep", jobRepository)
                .<AccountStatementDataDTO, Statement>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }
}
