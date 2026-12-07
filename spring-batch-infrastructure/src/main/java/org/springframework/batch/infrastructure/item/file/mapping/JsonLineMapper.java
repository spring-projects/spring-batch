/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import java.util.Map;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.batch.infrastructure.item.file.LineMapper;

/**
 * Interpret a line as a JSON object and parse it up to a Map. The line should be a
 * standard JSON object, starting with "{" and ending with "}" and composed of
 * <code>name:value</code> pairs separated by commas. Whitespace is ignored, e.g.
 *
 * <pre>
 * { "foo" : "bar", "value" : 123 }
 * </pre>
 *
 * The values can also be JSON objects (which are converted to maps):
 *
 * <pre>
 * { "foo": "bar", "map": { "one": 1, "two": 2}}
 * </pre>
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JsonLineMapper implements LineMapper<Map<String, Object>> {

	private final JsonMapper jsonMapper;

	/**
	 * Create a new {@link JsonLineMapper} with a default {@link JsonMapper}.
	 */
	public JsonLineMapper() {
		this(new JsonMapper());
	}

	/**
	 * Create a new {@link JsonLineMapper} with the provided {@link JsonMapper}.
	 * @param jsonMapper the json mapper to use
	 * @since 6.0
	 */
	public JsonLineMapper(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	/**
	 * Interpret the line as a Json object and create a Map from it.
	 *
	 * @see LineMapper#mapLine(String, int)
	 */
	@Override
	@SuppressWarnings("unchecked")
	public Map<String, Object> mapLine(String line, int lineNumber) throws Exception {
		return this.jsonMapper.readValue(line, Map.class);
	}

}
