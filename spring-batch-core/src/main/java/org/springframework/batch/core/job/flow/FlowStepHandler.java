/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.SimpleStepHandler;
import org.springframework.batch.core.job.StartLimitExceededException;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.ExecutionContext;

/**
 * Step handler scoped to one flow execution, including its parallel branches.
 */
final class FlowStepHandler extends SimpleStepHandler {

	private final Set<Long> completedStepExecutions = ConcurrentHashMap.newKeySet();

	FlowStepHandler(JobRepository jobRepository) {
		super(jobRepository);
	}

	FlowStepHandler(JobRepository jobRepository, ExecutionContext executionContext) {
		super(jobRepository, executionContext);
	}

	@Override
	protected boolean shouldStart(@Nullable StepExecution lastStepExecution, JobExecution jobExecution, Step step)
			throws JobRestartException, StartLimitExceededException {
		// A skipped step has no execution in the current job execution. Seeing the
		// same completed execution again means the flow has looped back to it.
		if (lastStepExecution != null && lastStepExecution.getStatus() == BatchStatus.COMPLETED
				&& !this.completedStepExecutions.add(lastStepExecution.getId())) {
			return super.shouldStart(null, jobExecution, step);
		}
		return super.shouldStart(lastStepExecution, jobExecution, step);
	}

}
