/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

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

	private final Map<Long, Set<String>> interruptions = new ConcurrentHashMap<>();

	// Split branches share this handler but recover independently.
	private final ThreadLocal<StepExecution> resumedStep = new ThreadLocal<>();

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
		if (lastStepExecution != null && isInterrupted(lastStepExecution)) {
			// Only a retry marks the end of recovery. A step can occur in multiple
			// subflows on the way to the failure without there being a loop.
			this.resumedStep.set(lastStepExecution);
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
		StepExecution resumed = this.resumedStep.get();
		if (previous == null || resumed == null) {
			return false;
		}
		long previousId = previous.getJobExecution().getId();
		if (previousId == resumed.getJobExecution().getId()) {
			return true;
		}
		// The retry may itself have failed. Only revisit an older completion if
		// the same step interrupted that execution too.
		return this.interruptions.computeIfAbsent(previousId, this::interruptedSteps).contains(resumed.getStepName());
	}

	private Set<String> interruptedSteps(long executionId) {
		JobExecution execution = getJobRepository().getJobExecution(executionId);
		if (execution == null) {
			return Set.of();
		}
		return execution.getStepExecutions()
			.stream()
			.filter(FlowStepHandler::isInterrupted)
			.map(StepExecution::getStepName)
			.collect(Collectors.toSet());
	}

	private static boolean isInterrupted(StepExecution execution) {
		return execution.getStatus() == BatchStatus.FAILED || execution.getStatus() == BatchStatus.STOPPED;
	}

	void close() {
		this.resumedStep.remove();
	}

}
