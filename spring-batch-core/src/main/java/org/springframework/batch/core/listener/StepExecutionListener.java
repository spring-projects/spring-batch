/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;

/**
 * Listener interface for the lifecycle of a {@link Step}.
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Parikshit Dutta
 */
public interface StepExecutionListener extends StepListener {

	/**
	 * Initialize the state of the listener with the {@link StepExecution} from the
	 * current scope.
	 * @param stepExecution instance of {@link StepExecution}.
	 */
	default void beforeStep(StepExecution stepExecution) {
	}

	/**
	 * Give a listener a chance to modify the exit status from a step. The value returned
	 * is combined with the normal exit status by using
	 * {@link ExitStatus#and(ExitStatus)}.
	 * <p>
	 * Called after execution of the step's processing logic (whether successful or
	 * failed). Throwing an exception in this method has no effect, as it is only logged.
	 * @param stepExecution a {@link StepExecution} instance.
	 * @return an {@link ExitStatus} to combine with the normal value. Return {@code null}
	 * (the default) to leave the old value unchanged.
	 */
	default @Nullable ExitStatus afterStep(StepExecution stepExecution) {
		return null;
	}

}
