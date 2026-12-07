/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import org.jspecify.annotations.Nullable;

/**
 * Exception indicating that some type of error has occurred while attempting to parse a
 * line of input into tokens.
 *
 * @author Lucas Ward
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 *
 */
public class FlatFileFormatException extends RuntimeException {

	private @Nullable String input;

	/**
	 * Create a new {@link FlatFileFormatException} based on a message.
	 * @param message the message for this exception
	 * @param input {@link String} containing the input for that caused this exception to
	 * be thrown.
	 */
	public FlatFileFormatException(String message, String input) {
		super(message);
		this.input = input;
	}

	/**
	 * Create a new {@link FlatFileFormatException} based on a message.
	 * @param message the message for this exception
	 */
	public FlatFileFormatException(String message) {
		super(message);
	}

	/**
	 * Create a new {@link FlatFileFormatException} based on a message and another
	 * exception.
	 * @param message the message for this exception
	 * @param cause the other exception
	 */
	public FlatFileFormatException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * Retrieve the input that caused this exception.
	 * @return String containing the input.
	 */
	public @Nullable String getInput() {
		return input;
	}

}
