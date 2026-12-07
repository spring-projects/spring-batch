/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import org.springframework.batch.core.configuration.DuplicateJobException;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.*;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class JobRegistryIntegrationTests {

	@Test
	void testRegistry() throws DuplicateJobException {
		SimpleJob job = new SimpleJob("testJob");
		JobRegistry jobRegistry = new MapJobRegistry();

		jobRegistry.register(job);

		assertEquals(1, jobRegistry.getJobNames().size());
		assertEquals(job.getName(), jobRegistry.getJobNames().iterator().next());
	}

	@Test
	void testDuplicateJobRegistration() {
		assertThrows(IllegalStateException.class,
				() -> new AnnotationConfigApplicationContext(JobConfigurationWithDuplicateJobs.class));
	}

	@Configuration
	@EnableBatchProcessing
	static class JobConfigurationWithDuplicateJobs {

		@Bean
		Job job1() {
			return new JobSupport("sameJobNameOnPurpose");
		}

		@Bean
		Job job2() {
			return new JobSupport("sameJobNameOnPurpose");
		}

		@Bean
		public JobRegistry jobRegistry() {
			return new MapJobRegistry();
		}

	}

}
