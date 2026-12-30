/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import com.google.gson.Gson;

/**
 * A json object marshaller that uses <a href="https://github.com/google/gson">Google
 * Gson</a> to marshal an object into a json representation.
 *
 * @param <T> type of objects to marshal
 * @author Mahmoud Ben Hassine
 * @since 4.1
 */
public class GsonJsonObjectMarshaller<T> implements JsonObjectMarshaller<T> {

	private Gson gson;

	public GsonJsonObjectMarshaller() {
		this(new Gson());
	}

	public GsonJsonObjectMarshaller(Gson gson) {
		this.gson = gson;
	}

	/**
	 * Set the {@link Gson} object to use.
	 * @param gson object to use
	 * @see #GsonJsonObjectMarshaller(Gson)
	 */
	public void setGson(Gson gson) {
		this.gson = gson;
	}

	@Override
	public String marshal(T item) {
		return gson.toJson(item);
	}

}
