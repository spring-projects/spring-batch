/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.ExecutionContext;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for the default methods of {@link JobRepository}.
 */
class JobRepositoryTests {

	@Test
	void testDefaultCreateStepExecutionWithContextFallsBackToTwoArgsVariant() {
		// given a repository that only implements createStepExecution(String,
		// JobExecution)
		JobRepository jobRepository = mock();
		JobExecution jobExecution = new JobExecution(1L, new JobInstance(1L, "job"), JobParameters.EMPTY);
		StepExecution stepExecution = new StepExecution(1L, "step", jobExecution);
		ExecutionContext stepExecutionContext = new ExecutionContext();
		stepExecutionContext.putString("foo", "bar");
		when(jobRepository.createStepExecution("step", jobExecution)).thenReturn(stepExecution);
		doCallRealMethod().when(jobRepository).createStepExecution(any(), any(), any());

		// when
		StepExecution result = jobRepository.createStepExecution("step", jobExecution, stepExecutionContext);

		// then the context is set on the step execution and persisted afterwards
		assertSame(stepExecution, result);
		assertSame(stepExecutionContext, result.getExecutionContext());
		InOrder inOrder = inOrder(jobRepository);
		inOrder.verify(jobRepository).createStepExecution("step", jobExecution);
		inOrder.verify(jobRepository).updateExecutionContext(stepExecution);
	}

}
