/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.job;

/**
 * Indicates the step's start limit has been exceeded.
 */
public class StartLimitExceededException extends RuntimeException {

	/**
	 * Constructor that sets the message for the exception.
	 * @param message The message for the exception.
	 */
	public StartLimitExceededException(String message) {
		super(message);
	}

}
