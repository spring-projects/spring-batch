/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInterruptedException;
import org.springframework.batch.core.job.StartLimitExceededException;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.FlowExecutor;
import org.springframework.batch.core.launch.JobRestartException;

/**
 * @author Dave Syer
 *
 */
public class JobFlowExecutorSupport implements FlowExecutor {

	@Override
	public String executeStep(Step step)
			throws JobInterruptedException, JobRestartException, StartLimitExceededException {
		return ExitStatus.COMPLETED.getExitCode();
	}

	@Override
	public @Nullable JobExecution getJobExecution() {
		return null;
	}

	@Override
	public @Nullable StepExecution getStepExecution() {
		return null;
	}

	@Override
	public void close(FlowExecution result) {
	}

	@Override
	public void abandonStepExecution() {
	}

	@Override
	public void updateJobExecutionStatus(FlowExecutionStatus status) {
	}

	@Override
	public boolean isRestart() {
		return false;
	}

	@Override
	public void addExitStatus(String code) {
	}

}
