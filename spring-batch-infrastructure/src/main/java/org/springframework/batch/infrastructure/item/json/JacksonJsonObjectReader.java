/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import java.io.InputStream;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ParseException;
import org.springframework.core.io.Resource;
import org.springframework.util.Assert;

/**
 * Implementation of {@link JsonObjectReader} based on Jackson 3.
 *
 * @param <T> type of the target object
 * @author Mahmoud Ben Hassine
 * @author Jimmy Praet
 * @since 4.1
 */
public class JacksonJsonObjectReader<T> implements JsonObjectReader<T> {

	private final Class<? extends T> itemType;

	private JsonMapper mapper;

	private @Nullable JsonParser jsonParser;

	private @Nullable InputStream inputStream;

	/**
	 * Create a new {@link JacksonJsonObjectReader} instance. This will initialize the
	 * reader with a default {@link JsonMapper} having
	 * {@link DeserializationFeature#FAIL_ON_TRAILING_TOKENS} and
	 * {@link DeserializationFeature#FAIL_ON_NULL_FOR_PRIMITIVES} disabled by default. If
	 * you want to customize the mapper, use
	 * {@link #JacksonJsonObjectReader(JsonMapper, Class)}.
	 * @param itemType the target item type
	 */
	public JacksonJsonObjectReader(Class<? extends T> itemType) {
		this(JsonMapper.builder()
			.disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
			.disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
			.build(), itemType);
	}

	/**
	 * Create a new {@link JacksonJsonObjectReader} instance.
	 * @param mapper the json mapper to use
	 * @param itemType the target item type
	 */
	public JacksonJsonObjectReader(JsonMapper mapper, Class<? extends T> itemType) {
		this.mapper = mapper;
		this.itemType = itemType;
	}

	/**
	 * Set the json mapper to use to map Json objects to domain objects.
	 * @param mapper the object mapper to use
	 * @see #JacksonJsonObjectReader(JsonMapper, Class)
	 */
	public void setMapper(JsonMapper mapper) {
		Assert.notNull(mapper, "The mapper must not be null");
		this.mapper = mapper;
	}

	@Override
	public void open(Resource resource) throws Exception {
		Assert.notNull(resource, "The resource must not be null");
		this.inputStream = resource.getInputStream();
		this.jsonParser = this.mapper.createParser(this.inputStream);
		Assert.state(this.jsonParser.nextToken() == JsonToken.START_ARRAY,
				"The Json input stream must start with an array of Json objects");
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public @Nullable T read() throws Exception {
		try {
			if (this.jsonParser.nextToken() == JsonToken.START_OBJECT) {
				return readObject();
			}
		}
		catch (JacksonException e) {
			throw new ParseException("Unable to read next JSON object", e);
		}
		return null;
	}

	@SuppressWarnings("DataFlowIssue")
	private T readObject() {
		int objectDepth = this.jsonParser.streamReadContext().getNestingDepth();
		try {
			return this.mapper.readValue(this.jsonParser, this.itemType);
		}
		catch (JacksonException e) {
			// A failed mapping leaves the cursor inside the malformed object, where the
			// next read would find a token other than START_OBJECT and report the end of
			// the input. Skipping to the end of the object keeps the remaining items
			// readable, so a fault-tolerant step can skip this one and carry on.
			skipToEndOfObject(objectDepth);
			throw e;
		}
	}

	@SuppressWarnings("DataFlowIssue")
	private void skipToEndOfObject(int objectDepth) {
		while (this.jsonParser.streamReadContext().getNestingDepth() >= objectDepth) {
			if (this.jsonParser.nextToken() == null) {
				return;
			}
		}
	}

	@Override
	public void close() throws Exception {
		if (inputStream != null) {
			inputStream.close();
		}
		if (jsonParser != null) {
			jsonParser.close();
		}
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public void jumpToItem(int itemIndex) throws Exception {
		for (int i = 0; i < itemIndex; i++) {
			if (this.jsonParser.nextToken() == JsonToken.START_OBJECT) {
				this.jsonParser.skipChildren();
			}
		}
	}

}
