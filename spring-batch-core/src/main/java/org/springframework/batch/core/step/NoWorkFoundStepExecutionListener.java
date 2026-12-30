/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.listener.StepExecutionListener;

/**
 * Fails the step if no items have been processed ( item count is 0).
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class NoWorkFoundStepExecutionListener implements StepExecutionListener {

	@Override
	public @Nullable ExitStatus afterStep(StepExecution stepExecution) {
		if (stepExecution.getReadCount() == 0) {
			return ExitStatus.FAILED;
		}
		return null;
	}

}
