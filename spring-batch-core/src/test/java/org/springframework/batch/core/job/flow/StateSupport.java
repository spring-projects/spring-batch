/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.flow.support.state.AbstractState;
import org.springframework.batch.core.step.StepExecution;

/**
 * Base class for {@link State} implementations in test cases.
 *
 * @author Dave Syer
 *
 */
public class StateSupport extends AbstractState {

	protected FlowExecutionStatus status;

	private int stepExecutionId = 0;

	public StateSupport(String name) {
		this(name, FlowExecutionStatus.COMPLETED);
	}

	public StateSupport(String name, FlowExecutionStatus status) {
		super(name);
		this.status = status;
	}

	@Override
	public FlowExecutionStatus handle(FlowExecutor executor) throws Exception {
		JobExecution jobExecution = executor.getJobExecution();
		StepExecution stepExecution = new StepExecution(++stepExecutionId, getName(), jobExecution);
		jobExecution.addStepExecution(stepExecution);
		return this.status;
	}

	@Override
	public boolean isEndState() {
		return false;
	}

}
