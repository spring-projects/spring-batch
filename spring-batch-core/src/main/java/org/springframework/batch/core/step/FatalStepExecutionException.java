/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import org.springframework.batch.core.job.UnexpectedJobExecutionException;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class FatalStepExecutionException extends UnexpectedJobExecutionException {

	/**
	 * @param msg the message to send to the caller
	 * @param nested the cause of this exception
	 */
	public FatalStepExecutionException(String msg, Throwable nested) {
		super(msg, nested);
	}

}
