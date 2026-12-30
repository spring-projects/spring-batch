/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ParseException;
import org.springframework.core.io.Resource;
import org.springframework.util.Assert;

/**
 * Implementation of {@link JsonObjectReader} based on
 * <a href="https://github.com/google/gson">Google Gson</a>.
 *
 * @param <T> type of the target object
 * @author Mahmoud Ben Hassine
 * @author Jimmy Praet
 * @since 4.1
 */
public class GsonJsonObjectReader<T> implements JsonObjectReader<T> {

	private final Class<? extends T> itemType;

	private Gson mapper;

	private @Nullable JsonReader jsonReader;

	private @Nullable InputStream inputStream;

	/**
	 * Create a new {@link GsonJsonObjectReader} instance.
	 * @param itemType the target item type
	 */
	public GsonJsonObjectReader(Class<? extends T> itemType) {
		this(new Gson(), itemType);
	}

	public GsonJsonObjectReader(Gson mapper, Class<? extends T> itemType) {
		this.mapper = mapper;
		this.itemType = itemType;
	}

	/**
	 * Set the object mapper to use to map Json objects to domain objects.
	 * @param mapper the object mapper to use
	 * @see #GsonJsonObjectReader(Gson, Class)
	 */
	public void setMapper(Gson mapper) {
		Assert.notNull(mapper, "The mapper must not be null");
		this.mapper = mapper;
	}

	@Override
	public void open(Resource resource) throws Exception {
		Assert.notNull(resource, "The resource must not be null");
		this.inputStream = resource.getInputStream();
		this.jsonReader = this.mapper.newJsonReader(new InputStreamReader(this.inputStream));
		Assert.state(this.jsonReader.peek() == JsonToken.BEGIN_ARRAY,
				"The Json input stream must start with an array of Json objects");
		this.jsonReader.beginArray();
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public @Nullable T read() throws Exception {
		try {
			if (this.jsonReader.hasNext()) {
				return this.mapper.fromJson(this.jsonReader, this.itemType);
			}
		}
		catch (IOException | JsonIOException | JsonSyntaxException e) {
			throw new ParseException("Unable to read next JSON object", e);
		}
		return null;
	}

	@Override
	public void close() throws Exception {
		if (inputStream != null) {
			inputStream.close();
		}
		if (jsonReader != null) {
			jsonReader.close();
		}
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public void jumpToItem(int itemIndex) throws Exception {
		for (int i = 0; i < itemIndex; i++) {
			this.jsonReader.skipValue();
		}
	}

}
