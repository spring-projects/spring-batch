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
import org.springframework.batch.core.scope.context.JobContext;
import org.springframework.batch.core.scope.context.JobSynchronizationManager;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;

/**
 * Step handler that distinguishes recovery from a new iteration of a flow. A job or flow
 * step creates one handler per execution. Subflows share that handler.
 *
 * @since 6.1.2
 */
final class FlowStepHandler extends SimpleStepHandler {

	private final Set<String> skippedSteps = ConcurrentHashMap.newKeySet();

	private final Set<String> stepsToRepeat = ConcurrentHashMap.newKeySet();

	// Split branches share this handler but recover independently.
	private final ThreadLocal<Long> resumedExecutionId = new ThreadLocal<>();

	private final boolean newIteration;

	FlowStepHandler(JobRepository jobRepository) {
		super(jobRepository);
		this.newIteration = false;
	}

	FlowStepHandler(JobRepository jobRepository, StepExecution parent) {
		super(jobRepository, parent.getExecutionContext());
		JobContext context = JobSynchronizationManager.getContext();
		this.newIteration = context != null && context.removeAttribute(iterationKey(parent.getStepName())) != null;
	}

	private static String iterationKey(String name) {
		return FlowStepHandler.class.getName() + "." + name;
	}

	@Override
	protected boolean shouldStart(@Nullable StepExecution lastStepExecution, JobExecution jobExecution, Step step)
			throws JobRestartException, StartLimitExceededException {
		if (lastStepExecution != null && (lastStepExecution.getStatus() == BatchStatus.FAILED
				|| lastStepExecution.getStatus() == BatchStatus.STOPPED)) {
			// Only a retry marks the end of recovery. A step can occur in multiple
			// subflows on the way to the failure without there being a loop.
			this.resumedExecutionId.set(lastStepExecution.getJobExecution().getId());
			this.stepsToRepeat.addAll(this.skippedSteps);
			this.stepsToRepeat.add(step.getName());
		}

		boolean completed = lastStepExecution != null && lastStepExecution.getStatus() == BatchStatus.COMPLETED;
		boolean repeat = (lastStepExecution == null || completed) && isNewIteration(step, lastStepExecution);
		boolean start = super.shouldStart((repeat ? null : lastStepExecution), jobExecution, step);
		if (!start && completed) {
			this.skippedSteps.add(step.getName());
		}
		if (start && repeat && step instanceof FlowStep) {
			// Pass the iteration boundary to the nested flow without persisting it.
			JobContext context = JobSynchronizationManager.getContext();
			if (context != null) {
				context.setAttribute(iterationKey(step.getName()), true);
			}
		}
		return start;
	}

	private boolean isNewIteration(Step step, @Nullable StepExecution previous) {
		if (this.newIteration || this.stepsToRepeat.contains(step.getName())) {
			return true;
		}
		// After a failure partway through a later iteration, the remaining steps
		// can still have completions from the previous iteration of the same run.
		Long resumedId = this.resumedExecutionId.get();
		return previous != null && resumedId != null && previous.getJobExecution().getId() == resumedId;
	}

	void close() {
		this.resumedExecutionId.remove();
	}

}
