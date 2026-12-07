/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.repository.dao;

import java.util.EnumSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Disabled
// FIXME passes in the IDE but not on the CLI - needs investigation
class OptimisticLockingFailureTests {

	private static final Set<BatchStatus> END_STATUSES = EnumSet.of(BatchStatus.COMPLETED, BatchStatus.FAILED,
			BatchStatus.STOPPED);

	@SuppressWarnings("removal")
	@Test
	void testAsyncStopOfStartingJob() throws Exception {
		ApplicationContext applicationContext = new ClassPathXmlApplicationContext(
				"org/springframework/batch/core/repository/dao/OptimisticLockingFailureTests-context.xml");
		Job job = applicationContext.getBean(Job.class);
		JobOperator jobOperator = applicationContext.getBean(JobOperator.class);
		JobRepository jobRepository = applicationContext.getBean(JobRepository.class);

		JobParameters jobParameters = new JobParametersBuilder().addLong("test", 1L).toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		Thread.sleep(1000);

		jobOperator.stop(jobExecution.getId());

		JobExecution lastJobExecution = jobRepository.getLastJobExecution("locking", jobParameters);
		while (lastJobExecution != null && !END_STATUSES.contains(lastJobExecution.getStatus())) {
			lastJobExecution = jobRepository.getLastJobExecution("locking", jobParameters);
		}

		int numStepExecutions = jobExecution.getStepExecutions().size();
		StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();
		String stepName = stepExecution.getStepName();
		BatchStatus stepExecutionStatus = stepExecution.getStatus();
		BatchStatus jobExecutionStatus = jobExecution.getStatus();

		assertEquals(1, numStepExecutions, "Should only be one StepExecution but got: " + numStepExecutions);
		assertEquals("step1", stepName, "Step name for execution should be step1 but got: " + stepName);
		assertEquals(stepExecutionStatus, BatchStatus.STOPPED,
				"Step execution status should be STOPPED but got: " + stepExecutionStatus);
		assertEquals(jobExecutionStatus, BatchStatus.STOPPED,
				"Job execution status should be STOPPED but got:" + jobExecutionStatus);

		JobExecution restartJobExecution = jobOperator.start(job, jobParameters);

		Thread.sleep(1000);

		lastJobExecution = jobRepository.getLastJobExecution("locking", jobParameters);
		while (lastJobExecution != null && !END_STATUSES.contains(lastJobExecution.getStatus())) {
			lastJobExecution = jobRepository.getLastJobExecution("locking", jobParameters);
		}

		int restartNumStepExecutions = restartJobExecution.getStepExecutions().size();
		assertEquals(2, restartNumStepExecutions,
				"Should be two StepExecution's on restart but got: " + restartNumStepExecutions);

		for (StepExecution restartStepExecution : restartJobExecution.getStepExecutions()) {
			BatchStatus restartStepExecutionStatus = restartStepExecution.getStatus();

			assertEquals(restartStepExecutionStatus, BatchStatus.COMPLETED,
					"Step execution status should be COMPLETED but got: " + restartStepExecutionStatus);
		}

		BatchStatus restartJobExecutionStatus = restartJobExecution.getStatus();
		assertEquals(restartJobExecutionStatus, BatchStatus.COMPLETED,
				"Job execution status should be COMPLETED but got:" + restartJobExecutionStatus);
	}

	public static class Writer implements ItemWriter<String> {

		@Override
		public void write(Chunk<? extends String> items) throws Exception {
		}

	}

	public static class SleepingTasklet implements Tasklet {

		@Override
		public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
				throws Exception {
			Thread.sleep(2000L);
			return RepeatStatus.FINISHED;
		}

	}

}
