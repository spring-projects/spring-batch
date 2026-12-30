/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.retry;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.batch.samples.domain.trade.Trade;
import org.springframework.batch.samples.domain.trade.internal.GeneratingTradeItemReader;
import org.springframework.batch.samples.support.RetrySampleItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class RetrySampleConfiguration {

	@Bean
	public Job retrySample(JobRepository jobRepository, Step step) {
		return new JobBuilder("retrySample", jobRepository).start(step).build();
	}

	@Bean
	protected Step step(JobRepository jobRepository, JdbcTransactionManager transactionManager) {
		return new StepBuilder("step", jobRepository).<Trade, Object>chunk(1)
			.transactionManager(transactionManager)
			.reader(reader())
			.writer(writer())
			.faultTolerant()
			.retry(Exception.class)
			.retryLimit(3)
			.build();
	}

	@Bean
	protected GeneratingTradeItemReader reader() {
		GeneratingTradeItemReader reader = new GeneratingTradeItemReader();
		reader.setLimit(10);
		return reader;
	}

	@Bean
	protected RetrySampleItemWriter<Object> writer() {
		return new RetrySampleItemWriter<>();
	}

}
