/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.loom;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * Configuration class that defines a {@link JobOperator} based on a
 * {@link VirtualThreadTaskExecutor}.
 *
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class JobConfigurationForLaunchingJobsWithVirtualThreads {

	@Bean
	public Job job(JobRepository jobRepository, JdbcTransactionManager transactionManager) {
		Step step = new StepBuilder("step", jobRepository).tasklet((contribution, chunkContext) -> {
			String message = Thread.currentThread() + ": Hello virtual threads world!";
			contribution.getStepExecution().getJobExecution().getExecutionContext().put("message", message);
			return RepeatStatus.FINISHED;
		}, transactionManager).build();
		return new JobBuilder("job", jobRepository).start(step).build();
	}

	@Bean
	public TaskExecutor taskExecutor() {
		return new VirtualThreadTaskExecutor("spring-batch-");
	}

}