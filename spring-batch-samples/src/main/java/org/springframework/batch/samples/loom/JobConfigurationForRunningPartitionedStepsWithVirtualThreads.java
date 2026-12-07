/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.loom;

import java.util.HashMap;
import java.util.Map;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.util.CollectionUtils;

/**
 * Configuration class that defines a partitioned step based on a
 * {@link VirtualThreadTaskExecutor}.
 *
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class JobConfigurationForRunningPartitionedStepsWithVirtualThreads {

	@Bean
	public Step managerStep(JobRepository jobRepository, Step workerStep, Partitioner partitioner) {
		return new StepBuilder("managerStep", jobRepository).partitioner(workerStep.getName(), partitioner)
			.step(workerStep)
			.gridSize(4)
			.taskExecutor(new VirtualThreadTaskExecutor("spring-batch-"))
			.build();
	}

	@Bean
	public Step workerStep(JobRepository jobRepository, JdbcTransactionManager transactionManager, Tasklet tasklet) {
		return new StepBuilder("workerStep", jobRepository).tasklet(tasklet, transactionManager).build();
	}

	@Bean
	@StepScope
	public Tasklet tasklet(@Value("#{stepExecutionContext['data']}") String partitionData) {
		return (contribution, chunkContext) -> {
			System.out.println(Thread.currentThread() + ": processing partition " + partitionData);
			return RepeatStatus.FINISHED;
		};
	}

	@Bean
	public Partitioner partitioner() {
		return gridSize -> {
			Map<String, ExecutionContext> partitionMap = CollectionUtils.newHashMap(gridSize);
			for (int i = 0; i < gridSize; i++) {
				ExecutionContext executionContext = new ExecutionContext();
				executionContext.put("data", "data" + i);
				String key = "partition" + i;
				partitionMap.put(key, executionContext);
			}
			return partitionMap;
		};
	}

	@Bean
	public Job job(JobRepository jobRepository, Step managerStep) {
		return new JobBuilder("job", jobRepository).start(managerStep).build();
	}

}