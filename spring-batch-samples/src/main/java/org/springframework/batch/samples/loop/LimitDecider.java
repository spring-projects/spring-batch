/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.loop;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;

/**
 * This decider will return "CONTINUE" until the limit it reached, at which point it will
 * return "COMPLETE".
 *
 * @author Dan Garrette
 * @since 2.0
 */
public class LimitDecider implements JobExecutionDecider {

	private int count = 0;

	private int limit = 1;

	@Override
	public FlowExecutionStatus decide(JobExecution jobExecution, @Nullable StepExecution stepExecution) {
		if (++count >= limit) {
			return new FlowExecutionStatus("COMPLETED");
		}
		else {
			return new FlowExecutionStatus("CONTINUE");
		}
	}

	/**
	 * @param limit number of times to return "CONTINUE"
	 */
	public void setLimit(int limit) {
		this.limit = limit;
	}

}
