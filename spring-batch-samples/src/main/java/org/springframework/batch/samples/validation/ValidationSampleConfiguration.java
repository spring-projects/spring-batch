/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.validation;

import java.util.Arrays;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.item.support.ListItemWriter;
import org.springframework.batch.infrastructure.item.validator.BeanValidatingItemProcessor;
import org.springframework.batch.samples.common.DataSourceConfiguration;
import org.springframework.batch.samples.validation.domain.Person;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * @author Mahmoud Ben Hassine
 */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(DataSourceConfiguration.class)
public class ValidationSampleConfiguration {

	@Bean
	public ListItemReader<Person> itemReader() {
		Person person1 = new Person(1, "foo");
		Person person2 = new Person(2, "");
		return new ListItemReader<>(Arrays.asList(person1, person2));
	}

	@Bean
	public ListItemWriter<Person> itemWriter() {
		return new ListItemWriter<>();
	}

	@Bean
	public BeanValidatingItemProcessor<Person> itemValidator() throws Exception {
		BeanValidatingItemProcessor<Person> validator = new BeanValidatingItemProcessor<>();
		validator.setFilter(true);
		validator.afterPropertiesSet();

		return validator;
	}

	@Bean
	public Step step(JobRepository jobRepository, JdbcTransactionManager transactionManager) throws Exception {
		return new StepBuilder("step", jobRepository).<Person, Person>chunk(1)
			.transactionManager(transactionManager)
			.reader(itemReader())
			.processor(itemValidator())
			.writer(itemWriter())
			.build();
	}

	@Bean
	public Job job(JobRepository jobRepository, Step step) throws Exception {
		return new JobBuilder("job", jobRepository).start(step).build();
	}

}
