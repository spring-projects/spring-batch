/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.partition;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
@SpringJUnitConfig
@DirtiesContext
class JmsIntegrationTests {

	private final Log logger = LogFactory.getLog(getClass());

	@Autowired
	private JobOperator jobOperator;

	@Autowired
	private Job job;

	@Autowired
	private JobRepository jobRepository;

	@Test
	void testSimpleProperties() {
		assertNotNull(jobOperator);
	}

	@Test
	void testLaunchJob() throws Exception {
		int before = jobRepository.findJobInstances(job.getName()).size();
		assertNotNull(jobOperator.start(job, new JobParameters()));
		List<JobInstance> jobInstances = jobRepository.findJobInstances(job.getName());
		int after = jobInstances.size();
		assertEquals(1, after - before);
		JobExecution jobExecution = jobRepository.getJobExecutions(jobInstances.get(jobInstances.size() - 1)).get(0);
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus(),
				jobExecution.getExitStatus().getExitDescription());
		assertEquals(3, jobExecution.getStepExecutions().size());
		for (StepExecution stepExecution : jobExecution.getStepExecutions()) {
			// BATCH-1703: we are using a map dao so the step executions in the job
			// execution are old and we need to
			// pull them back out of the repository...
			stepExecution = jobRepository.getStepExecution(stepExecution.getId());
			logger.debug(String.valueOf(stepExecution));
			assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus());
		}
	}

}
