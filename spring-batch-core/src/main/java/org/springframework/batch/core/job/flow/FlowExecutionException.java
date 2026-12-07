/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class FlowExecutionException extends Exception {

	/**
	 * @param message the error message.
	 */
	public FlowExecutionException(String message) {
		super(message);
	}

	/**
	 * @param message the error message.
	 * @param cause instance of {@link Throwable} that caused this exception.
	 */
	public FlowExecutionException(String message, Throwable cause) {
		super(message, cause);
	}

}
