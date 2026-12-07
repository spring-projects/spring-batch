/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import org.springframework.batch.infrastructure.support.DatabaseType;
import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.support.JdbcTransactionManager;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author Henning Pöttker
 * @author Mahmoud Ben Hassine
 */
class BatchTestContextBeanPostProcessorTests {

	private GenericApplicationContext applicationContext;

	@BeforeEach
	void setUp() {
		this.applicationContext = new AnnotationConfigApplicationContext(BatchConfiguration.class);
		this.applicationContext.registerBean(JobOperatorTestUtils.class);
	}

	@AfterEach
	void tearDown() {
		if (this.applicationContext != null) {
			this.applicationContext.close();
		}
	}

	@Test
	void testContextWithoutJobBean() {
		var jobOperatorTestUtils = this.applicationContext.getBean(JobOperatorTestUtils.class);
		assertNotNull(jobOperatorTestUtils);
		assertNull(jobOperatorTestUtils.getJob());
	}

	@Test
	void testContextWithUniqueJobBean() {
		applicationContext.registerBean(StubJob.class);
		var jobOperatorTestUtils = this.applicationContext.getBean(JobOperatorTestUtils.class);
		assertNotNull(jobOperatorTestUtils.getJob());
	}

	@Test
	void testContextWithTwoJobBeans() {
		this.applicationContext.registerBean("jobA", StubJob.class);
		this.applicationContext.registerBean("jobB", StubJob.class);
		var jobOperatorTestUtils = applicationContext.getBean(JobOperatorTestUtils.class);
		assertNotNull(jobOperatorTestUtils);
		assertNull(jobOperatorTestUtils.getJob());
	}

	static class StubJob implements Job {

		@Override
		public String getName() {
			return "name";
		}

		@Override
		public void execute(JobExecution execution) {
		}

	}

	@Configuration
	@EnableBatchProcessing
	static class BatchConfiguration {

		@Bean
		DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.HSQL)
				.addScript(DatabaseType.HSQL.getProductSchemaDrop())
				.addScript(DatabaseType.HSQL.getProductSchema())
				.generateUniqueName(true)
				.build();
		}

		@Bean
		JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

		@Bean
		static BatchTestContextBeanPostProcessor beanPostProcessor() {
			return new BatchTestContextBeanPostProcessor();
		}

	}

}
