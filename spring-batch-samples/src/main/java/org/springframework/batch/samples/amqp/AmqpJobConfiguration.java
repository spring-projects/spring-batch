/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.amqp;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.amqp.builder.AmqpItemReaderBuilder;
import org.springframework.batch.infrastructure.item.amqp.builder.AmqpItemWriterBuilder;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * Sample Configuration to demonstrate a simple reader and writer for AMQP.
 *
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class AmqpJobConfiguration {

	@Bean
	public Job job(JobRepository jobRepository, Step step) {
		return new JobBuilder("amqp-config-job", jobRepository).start(step).build();
	}

	@Bean
	public Step step(JobRepository jobRepository, JdbcTransactionManager transactionManager,
			RabbitTemplate rabbitInputTemplate, RabbitTemplate rabbitOutputTemplate) {
		return new StepBuilder("step", jobRepository).<String, String>chunk(1)
			.transactionManager(transactionManager)
			.reader(amqpItemReader(rabbitInputTemplate))
			.processor(new MessageProcessor())
			.writer(amqpItemWriter(rabbitOutputTemplate))
			.build();
	}

	/**
	 * Reads from the designated queue.
	 * @param rabbitInputTemplate the template to be used by the {@link ItemReader}.
	 * @return instance of {@link ItemReader}.
	 */
	@Bean
	public ItemReader<String> amqpItemReader(RabbitTemplate rabbitInputTemplate) {
		AmqpItemReaderBuilder<String> builder = new AmqpItemReaderBuilder<>();
		return builder.amqpTemplate(rabbitInputTemplate).build();
	}

	/**
	 * Reads from the designated destination.
	 * @param rabbitOutputTemplate the template to be used by the {@link ItemWriter}.
	 * @return instance of {@link ItemWriter}.
	 */
	@Bean
	public ItemWriter<String> amqpItemWriter(RabbitTemplate rabbitOutputTemplate) {
		AmqpItemWriterBuilder<String> builder = new AmqpItemWriterBuilder<>();
		return builder.amqpTemplate(rabbitOutputTemplate).build();
	}

}
