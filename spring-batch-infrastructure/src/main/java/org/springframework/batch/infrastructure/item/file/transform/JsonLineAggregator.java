/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

import org.springframework.batch.infrastructure.item.file.mapping.JsonLineMapper;
import org.springframework.batch.infrastructure.item.json.JsonObjectMarshaller;
import org.springframework.util.Assert;

/**
 * A {@link LineAggregator} implementation that converts objects into
 * <a href="https://jsonlines.org">JSON Lines</a>, using a {@link JsonObjectMarshaller}.
 * This makes the aggregator agnostic to the JSON library: Jackson and Gson
 * implementations of {@link JsonObjectMarshaller} are provided.
 * <p>
 * Each item is aggregated into a single line, so the marshaller must produce a JSON
 * object that fits on one line (that is, it must not pretty-print). This is the case of
 * the default Jackson and Gson marshallers.
 *
 * @param <T> type of the items to aggregate
 * @author Yanming Zhou
 * @author Mahmoud Ben Hassine
 * @since 6.1
 * @see JsonLineMapper
 */
public class JsonLineAggregator<T> implements LineAggregator<T> {

	private final JsonObjectMarshaller<T> jsonObjectMarshaller;

	/**
	 * Create a new {@link JsonLineAggregator} with the provided
	 * {@link JsonObjectMarshaller}.
	 * @param jsonObjectMarshaller the marshaller used to convert an item to a JSON object
	 */
	public JsonLineAggregator(JsonObjectMarshaller<T> jsonObjectMarshaller) {
		Assert.notNull(jsonObjectMarshaller, "The json object marshaller must not be null");
		this.jsonObjectMarshaller = jsonObjectMarshaller;
	}

	/**
	 * Marshal the provided item into JSON string.
	 * @param item value to be converted
	 * @return JSON string
	 */
	@Override
	public String aggregate(T item) {
		return jsonObjectMarshaller.marshal(item);
	}

}
