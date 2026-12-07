/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

/**
 * Exception indicating that an incorrect number of tokens have been found while parsing a
 * file.
 *
 * @author Lucas Ward
 * @author "Michael Minella"
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 * @since 1.1
 */
public class IncorrectTokenCountException extends FlatFileFormatException {

	private final int actualCount;

	private final int expectedCount;

	public IncorrectTokenCountException(String message, int expectedCount, int actualCount, String input) {
		super(message, input);
		this.expectedCount = expectedCount;
		this.actualCount = actualCount;
	}

	public IncorrectTokenCountException(String message, int expectedCount, int actualCount) {
		super(message);
		this.expectedCount = expectedCount;
		this.actualCount = actualCount;
	}

	public IncorrectTokenCountException(int expectedCount, int actualCount, String input) {
		super("Incorrect number of tokens found in record: expected " + expectedCount + " actual " + actualCount,
				input);
		this.expectedCount = expectedCount;
		this.actualCount = actualCount;
	}

	public IncorrectTokenCountException(int expectedCount, int actualCount) {
		super("Incorrect number of tokens found in record: expected " + expectedCount + " actual " + actualCount);
		this.actualCount = actualCount;
		this.expectedCount = expectedCount;
	}

	public int getActualCount() {
		return actualCount;
	}

	public int getExpectedCount() {
		return expectedCount;
	}

}
