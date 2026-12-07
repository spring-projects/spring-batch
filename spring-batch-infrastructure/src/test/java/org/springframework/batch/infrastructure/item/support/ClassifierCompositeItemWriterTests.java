/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ClassifierCompositeItemWriter;
import org.springframework.classify.PatternMatchingClassifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Dave Syer
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 *
 */
class ClassifierCompositeItemWriterTests {

	private final ClassifierCompositeItemWriter<String> writer = new ClassifierCompositeItemWriter<>();

	private final Chunk defaults = new Chunk<>();

	private final Chunk foos = new Chunk<>();

	@Test
	void testWrite() throws Exception {
		Map<String, ItemWriter<String>> map = new HashMap<>();
		ItemWriter<String> fooWriter = chunk -> foos.addAll(chunk.getItems());
		ItemWriter<String> defaultWriter = chunk -> defaults.addAll(chunk.getItems());
		map.put("foo", fooWriter);
		map.put("*", defaultWriter);
		writer.setClassifier(new PatternMatchingClassifier(map));
		writer.write(Chunk.of("foo", "foo", "one", "two", "three"));
		assertIterableEquals(Chunk.of("foo", "foo"), foos);
		assertIterableEquals(Chunk.of("one", "two", "three"), defaults);
	}

	@Test
	void testSetNullClassifier() {
		ClassifierCompositeItemWriter<String> writer = new ClassifierCompositeItemWriter<>();
		Exception exception = assertThrows(IllegalArgumentException.class, () -> writer.setClassifier(null));
		assertEquals("A classifier is required.", exception.getMessage());
	}

}
