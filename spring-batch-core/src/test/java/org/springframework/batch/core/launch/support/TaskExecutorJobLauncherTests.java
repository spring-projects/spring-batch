/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobRepository;

import static org.mockito.Mockito.mock;

/**
 * Tests for {@link TaskExecutorJobLauncher}.
 *
 * @author Jeongwook Ko
 */
@SuppressWarnings("removal")
class TaskExecutorJobLauncherTests {

	private final JobRepository jobRepository = mock();

	private TaskExecutorJobLauncher jobLauncher;

	@BeforeEach
	void setUp() throws Exception {
		jobLauncher = new TaskExecutorJobLauncher();
		jobLauncher.setJobRepository(jobRepository);
		jobLauncher.afterPropertiesSet();
	}

	@Test
	void testRunWithRunningJobExecution() {
		// given
		String jobName = "job";
		JobParameters jobParameters = JobParameters.EMPTY;
		Job job = mock();
		Mockito.when(job.getName()).thenReturn(jobName);
		JobInstance jobInstance = new JobInstance(1L, jobName);
		JobExecution runningJobExecution = new JobExecution(2L, jobInstance, jobParameters);
		runningJobExecution.setStatus(BatchStatus.STARTED);
		Mockito.when(jobRepository.getJobInstance(jobName, jobParameters)).thenReturn(jobInstance);
		Mockito.when(jobRepository.getLastJobExecution(jobInstance)).thenReturn(runningJobExecution);

		// when
		JobExecutionAlreadyRunningException exception = Assertions
			.assertThrows(JobExecutionAlreadyRunningException.class, () -> jobLauncher.run(job, jobParameters));

		// then
		Assertions.assertEquals("A job execution for this job is already running: " + runningJobExecution,
				exception.getMessage());
		// the message should report the running job execution, not the job instance
		Assertions.assertTrue(exception.getMessage().contains("status=" + BatchStatus.STARTED));
	}

}
