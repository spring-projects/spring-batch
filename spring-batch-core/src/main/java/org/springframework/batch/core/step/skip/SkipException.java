/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.skip;

import org.springframework.batch.core.job.UnexpectedJobExecutionException;

/**
 * Base exception indicating that the skip has failed or caused a failure.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public abstract class SkipException extends UnexpectedJobExecutionException {

	/**
	 * @param msg the message
	 * @param nested the cause
	 */
	public SkipException(String msg, Throwable nested) {
		super(msg, nested);
	}

	/**
	 * @param msg the message
	 */
	public SkipException(String msg) {
		super(msg);
	}

}
