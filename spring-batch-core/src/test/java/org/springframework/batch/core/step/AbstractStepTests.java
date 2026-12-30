/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.repository.JobRepository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link AbstractStep}.
 */
class AbstractStepTests {

	@Test
	void testEndTimeInListener() throws Exception {
		// given
		StepExecution execution = new StepExecution(1L, "step",
				new JobExecution(0L, new JobInstance(1L, "job"), new JobParameters()));
		JobRepository jobRepository = mock();
		AbstractStep tested = new AbstractStep(jobRepository) {
			@Override
			protected void doExecute(StepExecution stepExecution) {
			}
		};
		Listener stepListener = new Listener();
		tested.setStepExecutionListeners(new StepExecutionListener[] { stepListener });
		tested.setJobRepository(jobRepository);

		// when
		tested.execute(execution);

		// then
		assertNotNull(stepListener.getStepEndTime());
	}

	@Test
	void testObservationRegistryMustNotBeNull() {
		// given
		AbstractStep tested = new AbstractStep(mock(JobRepository.class)) {
			@Override
			protected void doExecute(StepExecution stepExecution) {
			}
		};

		// when / then
		assertThrows(IllegalArgumentException.class, () -> tested.setObservationRegistry(null));
	}

	static class Listener implements StepExecutionListener {

		private LocalDateTime stepEndTime;

		@Override
		public ExitStatus afterStep(StepExecution stepExecution) {
			this.stepEndTime = stepExecution.getEndTime();
			return ExitStatus.COMPLETED;
		}

		public LocalDateTime getStepEndTime() {
			return this.stepEndTime;
		}

	}

}
