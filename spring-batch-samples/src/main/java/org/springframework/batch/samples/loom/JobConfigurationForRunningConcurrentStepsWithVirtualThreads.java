/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.loom;

import java.util.Arrays;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * Configuration class that defines a concurrent chunk-oriented step based on a
 * {@link VirtualThreadTaskExecutor}.
 *
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class JobConfigurationForRunningConcurrentStepsWithVirtualThreads {

	@Bean
	public ItemReader<Integer> itemReader() {
		return new ListItemReader<>(Arrays.asList(1, 2, 3, 4, 5, 6)) {
			final Lock lock = new ReentrantLock();

			@Override
			public Integer read() {
				this.lock.lock();
				try {
					Integer item = super.read();
					System.out.println(Thread.currentThread() + ": reading item " + item);
					return item;
				}
				finally {
					this.lock.unlock();
				}
			}
		};
	}

	@Bean
	public ItemWriter<Integer> itemWriter() {
		return items -> {
			for (Integer item : items) {
				System.out.println(Thread.currentThread() + ": writing item " + item);
			}
		};
	}

	@Bean
	public Job job(JobRepository jobRepository, JdbcTransactionManager transactionManager,
			ItemReader<Integer> itemReader, ItemWriter<Integer> itemWriter) {
		Step step = new StepBuilder("step", jobRepository).<Integer, Integer>chunk(2)
			.transactionManager(transactionManager)
			.reader(itemReader)
			.writer(itemWriter)
			.taskExecutor(new VirtualThreadTaskExecutor("spring-batch-"))
			.build();
		return new JobBuilder("job", jobRepository).start(step).build();
	}

}