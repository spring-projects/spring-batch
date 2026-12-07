/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ClassifierCompositeItemWriter;
import org.springframework.batch.infrastructure.item.support.builder.ClassifierCompositeItemWriterBuilder;
import org.springframework.classify.PatternMatchingClassifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 */
class ClassifierCompositeItemWriterBuilderTests {

	private final Chunk defaults = new Chunk();

	private final Chunk foos = new Chunk();

	@Test
	void testWrite() throws Exception {
		Map<String, ItemWriter<? super String>> map = new HashMap<>();
		ItemWriter<String> fooWriter = chunk -> foos.addAll(chunk.getItems());
		ItemWriter<String> defaultWriter = chunk -> defaults.addAll(chunk.getItems());
		map.put("foo", fooWriter);
		map.put("*", defaultWriter);
		ClassifierCompositeItemWriter<String> writer = new ClassifierCompositeItemWriterBuilder<String>()
			.classifier(new PatternMatchingClassifier<>(map))
			.build();

		writer.write(Chunk.of("foo", "foo", "one", "two", "three"));
		assertIterableEquals(Chunk.of("foo", "foo"), foos);
		assertIterableEquals(Chunk.of("one", "two", "three"), defaults);
	}

	@Test
	void testSetNullClassifier() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new ClassifierCompositeItemWriterBuilder<>().build());
		assertEquals("A classifier is required.", exception.getMessage());
	}

}
