/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.batch.infrastructure.item.ItemStreamException;

/**
 * A json object marshaller that uses Jackson 3 to marshal an object into a json
 * representation.
 *
 * @param <T> type of objects to marshal
 * @author Mahmoud Ben Hassine
 * @since 4.1
 */
public class JacksonJsonObjectMarshaller<T> implements JsonObjectMarshaller<T> {

	private JsonMapper jsonMapper;

	public JacksonJsonObjectMarshaller() {
		this(new JsonMapper());
	}

	public JacksonJsonObjectMarshaller(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	/**
	 * Set the {@link JsonMapper} to use.
	 * @param jsonMapper to use
	 * @see #JacksonJsonObjectMarshaller(JsonMapper)
	 */
	public void setJsonMapper(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public String marshal(T item) {
		try {
			return this.jsonMapper.writeValueAsString(item);
		}
		catch (JacksonException e) {
			throw new ItemStreamException("Unable to marshal object " + item + " to Json", e);
		}
	}

}
