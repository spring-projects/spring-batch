/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow.support.state;

import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.FlowExecutor;
import org.springframework.batch.core.job.flow.State;

/**
 * @author Dave Syer
 * @since 2.0
 */
public abstract class AbstractState implements State {

	private final String name;

	/**
	 * @param name of the state.
	 */
	public AbstractState(String name) {
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return getClass().getSimpleName() + ": name=[" + name + "]";
	}

	@Override
	public abstract FlowExecutionStatus handle(FlowExecutor executor) throws Exception;

}
