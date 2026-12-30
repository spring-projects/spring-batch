/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import java.util.Collection;

/**
 * @author Dave Syer
 * @since 2.0
 */
public interface Flow {

	/**
	 * @return the name of the flow
	 */
	String getName();

	/**
	 * Retrieve the State with the given name. If there is no State with the given name,
	 * then return null.
	 * @param stateName the name of the state to retrieve
	 * @return the State
	 */
	State getState(String stateName);

	/**
	 * @param executor the {@link FlowExecutor} instance to use for the flow execution.
	 * @return a {@link FlowExecution} containing the exit status of the flow.
	 * @throws FlowExecutionException thrown if error occurs during flow execution.
	 */
	FlowExecution start(FlowExecutor executor) throws FlowExecutionException;

	/**
	 * @param stateName the name of the state to resume on.
	 * @param executor the context to be passed into each state executed.
	 * @return a {@link FlowExecution} containing the exit status of the flow.
	 * @throws FlowExecutionException thrown if error occurs during flow execution.
	 */
	FlowExecution resume(String stateName, FlowExecutor executor) throws FlowExecutionException;

	/**
	 * Convenient accessor for clients needing to explore the states of this flow.
	 * @return the states
	 */
	Collection<State> getStates();

}