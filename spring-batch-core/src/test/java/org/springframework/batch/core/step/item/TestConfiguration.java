/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.item;

import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.Resource;

@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
@Import(JdbcInfrastructureConfiguration.class)
public class TestConfiguration {

	@Bean
	@StepScope
	public FlatFileItemReader<Person> itemReader(@Value("#{jobParameters['file']}") Resource file) {
		return new FlatFileItemReaderBuilder<Person>().name("personItemReader")
			.resource(file)
			.delimited()
			.names("id", "name")
			.targetType(Person.class)
			.build();
	}

	@Bean
	@StepScope
	public PersonItemProcessor itemProcessor() {
		return new PersonItemProcessor();
	}

	@Bean
	public JdbcBatchItemWriter<Person> itemWriter(DataSource dataSource) {
		String sql = "insert into person_target (id, name) values (:id, :name)";
		return new JdbcBatchItemWriterBuilder<Person>().dataSource(dataSource).sql(sql).beanMapped().build();
	}

	@Bean
	public Job job(JobRepository jobRepository, Step step) {
		return new JobBuilder(jobRepository).start(step).build();
	}

	/**
	 * A concrete type, returned by the step scoped bean method above: a bean method that
	 * returns the {@link ItemProcessor} interface would be proxied through that
	 * interface, and the implementing class could not be queried for listener
	 * annotations.
	 */
	public static class PersonItemProcessor implements ItemProcessor<Person, Person> {

		@Override
		public Person process(Person item) throws Exception {
			if (System.getProperty("fail") != null) {
				throw new Exception("Unable to process item " + item);
			}
			return new Person(item.id(), item.name().toUpperCase());
		}

	}

}
