/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.NonTransientResourceException;

/**
 * Exception thrown when errors are encountered with the underlying resource.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class NonTransientFlatFileException extends NonTransientResourceException {

	private @Nullable String input;

	private int lineNumber;

	public NonTransientFlatFileException(String message, Throwable cause) {
		super(message, cause);
	}

	public NonTransientFlatFileException(String message, String input) {
		super(message);
		this.input = input;
	}

	public NonTransientFlatFileException(String message, String input, int lineNumber) {
		super(message);
		this.input = input;
		this.lineNumber = lineNumber;
	}

	public NonTransientFlatFileException(String message, Throwable cause, String input, int lineNumber) {
		super(message, cause);
		this.input = input;
		this.lineNumber = lineNumber;
	}

	public @Nullable String getInput() {
		return input;
	}

	public int getLineNumber() {
		return lineNumber;
	}

}
