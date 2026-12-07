/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import org.springframework.batch.infrastructure.item.ParseException;

/**
 * Exception thrown when errors are encountered parsing flat files. The original input,
 * typically a line, can be passed in, so that latter catches can write out the original
 * input to a log, or an error table.
 *
 * @author Lucas Ward
 * @author Ben Hale
 * @author Mahmoud Ben Hassine
 */
public class FlatFileParseException extends ParseException {

	private final String input;

	private int lineNumber;

	public FlatFileParseException(String message, String input) {
		super(message);
		this.input = input;
	}

	public FlatFileParseException(String message, String input, int lineNumber) {
		super(message);
		this.input = input;
		this.lineNumber = lineNumber;
	}

	public FlatFileParseException(String message, Throwable cause, String input, int lineNumber) {
		super(message, cause);
		this.input = input;
		this.lineNumber = lineNumber;
	}

	public String getInput() {
		return input;
	}

	public int getLineNumber() {
		return lineNumber;
	}

}
