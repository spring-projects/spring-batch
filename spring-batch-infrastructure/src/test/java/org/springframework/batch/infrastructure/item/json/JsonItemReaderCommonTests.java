/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import org.springframework.batch.infrastructure.item.AbstractItemStreamItemReaderTests;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.core.io.ByteArrayResource;

/**
 * @author Mahmoud Ben Hassine
 */
abstract class JsonItemReaderCommonTests extends AbstractItemStreamItemReaderTests {

	private static final String FOOS = """
			[
			  {"value":1},
			  {"value":2},
			  {"value":3},
			  {"value":4},
			  {"value":5}
			]
			""";

	protected abstract JsonObjectReader<Foo> getJsonObjectReader();

	@Override
	protected ItemReader<Foo> getItemReader() {
		ByteArrayResource resource = new ByteArrayResource(FOOS.getBytes());
		JsonObjectReader<Foo> jsonObjectReader = getJsonObjectReader();
		JsonItemReader<Foo> itemReader = new JsonItemReader<>(resource, jsonObjectReader);
		itemReader.setName("fooJsonItemReader");
		return itemReader;
	}

	@Override
	protected void pointToEmptyInput(ItemReader<Foo> tested) {
		JsonItemReader<Foo> reader = (JsonItemReader<Foo>) tested;
		reader.setResource(new ByteArrayResource("[]".getBytes()));

		reader.open(new ExecutionContext());
	}

}
