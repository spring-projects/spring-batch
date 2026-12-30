/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.separator;

import org.jspecify.annotations.Nullable;
import org.springframework.util.StringUtils;

/**
 * JSON-based record separator. Waits for a valid JSON object before returning a complete
 * line. A valid object has balanced braces ({}), possibly nested, and ends with a closing
 * brace. This separator can be used to split a stream into JSON objects, even if those
 * objects are spread over multiple lines, e.g.
 *
 * <pre>
 * {"foo": "bar",
 *  "value": { "spam": 2 }}
 *  {"foo": "rab",
 *  "value": { "spam": 3, "foo": "bar" }}
 * </pre>
 *
 * @author Dave Syer
 *
 */
public class JsonRecordSeparatorPolicy extends SimpleRecordSeparatorPolicy {

	/**
	 * True if the line can be parsed to a JSON object.
	 *
	 * @see RecordSeparatorPolicy#isEndOfRecord(String)
	 */
	@Override
	public boolean isEndOfRecord(@Nullable String line) {
		return line != null && StringUtils.countOccurrencesOf(line, "{") == StringUtils.countOccurrencesOf(line, "}")
				&& line.trim().endsWith("}");
	}

}
