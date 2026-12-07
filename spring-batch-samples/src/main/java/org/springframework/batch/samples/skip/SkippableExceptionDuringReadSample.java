/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.skip;

import java.util.Arrays;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class SkippableExceptionDuringReadSample {

	private final PlatformTransactionManager transactionManager;

	public SkippableExceptionDuringReadSample(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	@Bean
	public ItemReader<Integer> itemReader() {
		return new ListItemReader<>(Arrays.asList(1, 2, 3, 4, 5, 6)) {
			@Override
			public Integer read() {
				Integer item = super.read();
				System.out.println("reading item = " + item);
				if (item != null && item.equals(5)) {
					System.out.println("Throwing exception on item " + item);
					throw new IllegalArgumentException("Sorry, no 5 here!");
				}
				return item;
			}
		};
	}

	@Bean
	public ItemProcessor<Integer, Integer> itemProcessor() {
		return item -> {
			System.out.println("processing item = " + item);
			return item;
		};
	}

	@Bean
	public ItemWriter<Integer> itemWriter() {
		return items -> {
			System.out.println("About to write chunk: " + items);
			for (Integer item : items) {
				System.out.println("writing item = " + item);
			}
		};
	}

	@Bean
	public Step step(JobRepository jobRepository) {
		return new StepBuilder("step", jobRepository).<Integer, Integer>chunk(3)
			.transactionManager(this.transactionManager)
			.reader(itemReader())
			.processor(itemProcessor())
			.writer(itemWriter())
			.faultTolerant()
			.skip(IllegalArgumentException.class)
			.skipLimit(3)
			.build();
	}

	@Bean
	public Job job(JobRepository jobRepository) {
		return new JobBuilder("job", jobRepository).start(step(jobRepository)).build();
	}

}
