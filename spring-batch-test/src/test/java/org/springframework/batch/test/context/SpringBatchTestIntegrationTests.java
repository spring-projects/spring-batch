/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.launch.support.JobOperatorFactoryBean;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.ResourcelessJobRepository;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * @author Stefano Cordio
 * @author Mahmoud Ben Hassine
 */
@SpringJUnitConfig
@SpringBatchTest
class SpringBatchTestIntegrationTests {

	@Autowired
	ApplicationContext context;

	@Nested
	class InnerWithoutSpringBatchTest extends BatchConfiguration {

		@Autowired
		ApplicationContext context;

		@Test
		void test() {
			assertSame(SpringBatchTestIntegrationTests.this.context, context);
			assertNotNull(context.getBean(JobOperatorTestUtils.class));
			assertNotNull(context.getBean(JobRepositoryTestUtils.class));
		}

	}

	@Nested
	@SpringBatchTest
	class InnerWithSpringBatchTest extends BatchConfiguration {

		@Autowired
		ApplicationContext context;

		@Test
		void test() {
			assertSame(SpringBatchTestIntegrationTests.this.context, context);
			assertNotNull(context.getBean(JobOperatorTestUtils.class));
			assertNotNull(context.getBean(JobRepositoryTestUtils.class));
		}

	}

	@Configuration
	static class BatchConfiguration {

		@Bean
		public JobRepository jobRepository() {
			return new ResourcelessJobRepository();
		}

		@Bean
		public JobOperatorFactoryBean jobOperator(JobRepository jobRepository) throws Exception {
			JobOperatorFactoryBean jobOperatorFactoryBean = new JobOperatorFactoryBean();
			jobOperatorFactoryBean.setJobRepository(jobRepository);
			return jobOperatorFactoryBean;
		}

	}

}
