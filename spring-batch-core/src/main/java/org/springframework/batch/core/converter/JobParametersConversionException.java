/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

/**
 * Exception to report an error when converting job parameters.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0
 */
public class JobParametersConversionException extends RuntimeException {

	/**
	 * Create a new {@link JobParametersConversionException}.
	 * @param message the message of the exception
	 */
	public JobParametersConversionException(String message) {
		super(message);
	}

	/**
	 * Create a new {@link JobParametersConversionException}.
	 * @param message the message of the exception
	 * @param cause the cause of the exception
	 */
	public JobParametersConversionException(String message, Throwable cause) {
		super(message, cause);
	}

}
