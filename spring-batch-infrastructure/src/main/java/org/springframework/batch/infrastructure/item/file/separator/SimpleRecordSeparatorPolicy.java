/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

/**
 * Simplest possible {@link RecordSeparatorPolicy} - treats all lines as record endings.
 *
 * @author Dave Syer
 *
 */
public class SimpleRecordSeparatorPolicy implements RecordSeparatorPolicy {

	/**
	 * Always returns true.
	 *
	 * @see RecordSeparatorPolicy#isEndOfRecord(java.lang.String)
	 */
	@Override
	public boolean isEndOfRecord(String line) {
		return true;
	}

	/**
	 * Pass the record through. Do nothing.
	 * @see RecordSeparatorPolicy#postProcess(java.lang.String)
	 */
	@Override
	public String postProcess(String record) {
		return record;
	}

	/**
	 * Pass the line through. Do nothing.
	 * @see RecordSeparatorPolicy#preProcess(java.lang.String)
	 */
	@Override
	public String preProcess(String line) {
		return line;
	}

}
