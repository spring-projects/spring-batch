/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.job.flow.support.state;

import java.util.Collection;
import java.util.Collections;

import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.FlowExecutor;
import org.springframework.batch.core.job.flow.FlowHolder;

/**
 * State that delegates to a Flow
 *
 * @author Dave Syer
 * @since 2.0
 */
public class FlowState extends AbstractState implements FlowHolder {

	private final Flow flow;

	/**
	 * @param flow the {@link Flow} to delegate to.
	 * @param name the name of the state.
	 */
	public FlowState(Flow flow, String name) {
		super(name);
		this.flow = flow;
	}

	/**
	 * @return the flows
	 */
	@Override
	public Collection<Flow> getFlows() {
		return Collections.singleton(flow);
	}

	@Override
	public FlowExecutionStatus handle(FlowExecutor executor) throws Exception {
		return flow.start(executor).getStatus();
	}

	@Override
	public boolean isEndState() {
		return false;
	}

}
