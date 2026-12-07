/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

import org.jspecify.annotations.Nullable;

/**
 * A {@link RecordSeparatorPolicy} that looks for an exact match for a String at the end
 * of a line (e.g. a semicolon).
 *
 * @author Dave Syer
 * @author Stefano Cordio
 */
public class SuffixRecordSeparatorPolicy extends DefaultRecordSeparatorPolicy {

	/**
	 * Default value for record terminator suffix.
	 */
	public static final String DEFAULT_SUFFIX = ";";

	private String suffix = DEFAULT_SUFFIX;

	private boolean ignoreWhitespace = true;

	/**
	 * Lines ending in this terminator String signal the end of a record.
	 * @param suffix suffix to indicate the end of a record
	 */
	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}

	/**
	 * Flag to indicate that the decision to terminate a record should ignore whitespace
	 * at the end of the line.
	 * @param ignoreWhitespace indicator
	 */
	public void setIgnoreWhitespace(boolean ignoreWhitespace) {
		this.ignoreWhitespace = ignoreWhitespace;
	}

	/**
	 * Return true if the line ends with the specified substring. By default, whitespace
	 * is trimmed before the comparison.
	 *
	 * @see RecordSeparatorPolicy#isEndOfRecord(String)
	 */
	@Override
	public boolean isEndOfRecord(String line) {
		String trimmed = ignoreWhitespace ? line.trim() : line;
		return trimmed.endsWith(suffix);
	}

	/**
	 * Remove the suffix from the end of the record.
	 *
	 * @see SimpleRecordSeparatorPolicy#postProcess(String)
	 */
	@Override
	public String postProcess(String record) {
		return record.substring(0, record.lastIndexOf(suffix));
	}

}
