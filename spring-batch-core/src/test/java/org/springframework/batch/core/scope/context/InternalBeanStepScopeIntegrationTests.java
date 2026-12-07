/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope.context;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author mminella
 */
class InternalBeanStepScopeIntegrationTests {

	@Test
	void testCommitIntervalJobParameter() throws Exception {
		ApplicationContext context = new ClassPathXmlApplicationContext(
				"/org/springframework/batch/core/scope/context/CommitIntervalJobParameter-context.xml");
		Job job = context.getBean(Job.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);

		JobExecution execution = jobOperator.start(job,
				new JobParametersBuilder().addLong("commit.interval", 1l).toJobParameters());

		assertEquals(BatchStatus.COMPLETED, execution.getStatus());
		assertEquals(2, execution.getStepExecutions().iterator().next().getReadCount());
		assertEquals(2, execution.getStepExecutions().iterator().next().getWriteCount());
	}

	@Test
	void testInvalidCommitIntervalJobParameter() throws Exception {
		ApplicationContext context = new ClassPathXmlApplicationContext(
				"/org/springframework/batch/core/scope/context/CommitIntervalJobParameter-context.xml");
		Job job = context.getBean(Job.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);

		JobExecution execution = jobOperator.start(job,
				new JobParametersBuilder().addLong("commit.intervall", 1l).toJobParameters());

		assertEquals(BatchStatus.FAILED, execution.getStatus());
	}

}
