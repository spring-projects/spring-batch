/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

/**
 * <p>
 * Marker interface defining a contract for periodically storing state and restoring from
 * that state should an error occur.
 * </p>
 *
 * @author Dave Syer
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public interface ItemStream {

	/**
	 * Open the stream for the provided {@link ExecutionContext}.
	 * @param executionContext current step's {@link ExecutionContext}. Will be the
	 * executionContext from the last run of the step on a restart.
	 * @throws IllegalArgumentException if context is null
	 */
	default void open(ExecutionContext executionContext) throws ItemStreamException {
	}

	/**
	 * Indicates that the execution context provided during open is about to be saved. If
	 * any state is remaining, but has not been put in the context, it should be added
	 * here.
	 * @param executionContext to be updated
	 * @throws IllegalArgumentException if executionContext is null.
	 */
	default void update(ExecutionContext executionContext) throws ItemStreamException {
	}

	/**
	 * If any resources are needed for the stream to operate they need to be destroyed
	 * here. Once this method has been called all other methods (except open) may throw an
	 * exception.
	 */
	default void close() throws ItemStreamException {
	}

}
