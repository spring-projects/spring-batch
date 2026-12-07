/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

/**
 * Exception indicating that the line size expected is different from what is expected.
 *
 * @author Lucas Ward
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @since 1.1
 */
public class IncorrectLineLengthException extends FlatFileFormatException {

	private final int actualLength;

	private final int expectedLength;

	/**
	 * @param message the message for this exception.
	 * @param expectedLength int containing the length that was expected.
	 * @param actualLength int containing the actual length.
	 * @param input the {@link String} that contained the contents that caused the
	 * exception to be thrown.
	 *
	 * @since 2.2.6
	 */
	public IncorrectLineLengthException(String message, int expectedLength, int actualLength, String input) {
		super(message, input);
		this.expectedLength = expectedLength;
		this.actualLength = actualLength;
	}

	/**
	 * @param message the message for this exception.
	 * @param expectedLength int containing the length that was expected.
	 * @param actualLength int containing the actual length.
	 */
	public IncorrectLineLengthException(String message, int expectedLength, int actualLength) {
		super(message);
		this.expectedLength = expectedLength;
		this.actualLength = actualLength;
	}

	/**
	 * @param expectedLength int containing the length that was expected.
	 * @param actualLength int containing the actual length.
	 * @param input the {@link String} that contained the contents that caused the
	 * exception to be thrown.
	 *
	 * @since 2.2.6
	 */
	public IncorrectLineLengthException(int expectedLength, int actualLength, String input) {
		super("Incorrect line length in record: expected " + expectedLength + " actual " + actualLength, input);
		this.actualLength = actualLength;
		this.expectedLength = expectedLength;
	}

	/**
	 * @param expectedLength int containing the length that was expected.
	 * @param actualLength int containing the actual length.
	 */
	public IncorrectLineLengthException(int expectedLength, int actualLength) {
		super("Incorrect line length in record: expected " + expectedLength + " actual " + actualLength);
		this.actualLength = actualLength;
		this.expectedLength = expectedLength;
	}

	/**
	 * Retrieves the actual length that was recorded for this exception.
	 * @return int containing the actual length.
	 */
	public int getActualLength() {
		return actualLength;
	}

	/**
	 * Retrieves the expected length that was recorded for this exception.
	 * @return int containing the expected length.
	 */
	public int getExpectedLength() {
		return expectedLength;
	}

}
