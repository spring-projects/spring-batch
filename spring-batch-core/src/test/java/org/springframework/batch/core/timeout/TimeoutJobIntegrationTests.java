/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = { "/simple-job-launcher-context.xml", "/META-INF/batch/timeoutJob.xml" })
public class TimeoutJobIntegrationTests {

	@Autowired
	private JobOperator jobOperator;

	@Autowired
	@Qualifier("chunkTimeoutJob")
	private Job chunkTimeoutJob;

	@Autowired
	@Qualifier("taskletTimeoutJob")
	private Job taskletTimeoutJob;

	@Test
	void testChunkTimeoutShouldFail() throws Exception {
		JobExecution execution = jobOperator.start(chunkTimeoutJob,
				new JobParametersBuilder().addLong("id", System.currentTimeMillis()).toJobParameters());
		assertEquals(BatchStatus.FAILED, execution.getStatus());
	}

	@Test
	void testTaskletTimeoutShouldFail() throws Exception {
		JobExecution execution = jobOperator.start(taskletTimeoutJob,
				new JobParametersBuilder().addLong("id", System.currentTimeMillis()).toJobParameters());
		assertEquals(BatchStatus.FAILED, execution.getStatus());
	}

}
