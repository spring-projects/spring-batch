/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.launch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
import org.springframework.batch.integration.JobSupport;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = { "/job-execution-context.xml" })
class JobLaunchingMessageHandlerTests {

	JobLaunchRequestHandler messageHandler;

	StubJobOperator jobOperator;

	@BeforeEach
	void setUp() {
		jobOperator = new StubJobOperator();
		messageHandler = new JobLaunchingMessageHandler(jobOperator);
	}

	@Test
	void testSimpleDelivery() throws Exception {
		messageHandler.launch(new JobLaunchRequest(new JobSupport("testjob"), null));

		assertEquals(1, jobOperator.jobs.size(), "Wrong job count");
		assertEquals("testjob", jobOperator.jobs.get(0).getName(), "Wrong job name");

	}

	private static class StubJobOperator extends TaskExecutorJobOperator {

		List<Job> jobs = new ArrayList<>();

		List<JobParameters> parameters = new ArrayList<>();

		AtomicLong jobId = new AtomicLong();

		@Override
		public JobExecution start(Job job, JobParameters jobParameters) {
			jobs.add(job);
			parameters.add(jobParameters);
			return new JobExecution(1L, new JobInstance(jobId.getAndIncrement(), job.getName()), jobParameters);
		}

	}

}
