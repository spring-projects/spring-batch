/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.support.ClassifierCompositeItemProcessor;
import org.springframework.classify.PatternMatchingClassifier;
import org.springframework.classify.SubclassClassifier;

/**
 * @author Jimmy Praet
 * @author Mahmoud Ben Hassine
 */
class ClassifierCompositeItemProcessorTests {

	@Test
	void testBasicClassifierCompositeItemProcessor() throws Exception {
		ClassifierCompositeItemProcessor<String, String> processor = new ClassifierCompositeItemProcessor<>();

		ItemProcessor<String, String> fooProcessor = new ItemProcessor<>() {

			@Override
			public @Nullable String process(String item) throws Exception {
				return "foo: " + item;
			}
		};
		ItemProcessor<String, String> defaultProcessor = new ItemProcessor<>() {

			@Override
			public @Nullable String process(String item) throws Exception {
				return item;
			}
		};

		Map<String, ItemProcessor<?, ? extends String>> routingConfiguration = new HashMap<>();
		routingConfiguration.put("foo", fooProcessor);
		routingConfiguration.put("*", defaultProcessor);
		processor.setClassifier(new PatternMatchingClassifier<>(routingConfiguration));

		assertEquals("bar", processor.process("bar"));
		assertEquals("foo: foo", processor.process("foo"));
		assertEquals("baz", processor.process("baz"));
	}

	/**
	 * Test the ClassifierCompositeItemProcessor with delegates that have more specific
	 * generic types for input as well as output.
	 */
	@Test
	void testGenericsClassifierCompositeItemProcessor() throws Exception {
		ClassifierCompositeItemProcessor<Number, CharSequence> processor = new ClassifierCompositeItemProcessor<>();

		ItemProcessor<Integer, String> intProcessor = new ItemProcessor<>() {

			@Override
			public @Nullable String process(Integer item) throws Exception {
				return "int: " + item;
			}
		};
		ItemProcessor<Long, StringBuffer> longProcessor = new ItemProcessor<>() {

			@Override
			public @Nullable StringBuffer process(Long item) throws Exception {
				return new StringBuffer("long: " + item);
			}
		};
		ItemProcessor<Number, StringBuilder> defaultProcessor = new ItemProcessor<>() {

			@Override
			public @Nullable StringBuilder process(Number item) throws Exception {
				return new StringBuilder("number: " + item);
			}
		};

		SubclassClassifier<Number, ItemProcessor<?, ? extends CharSequence>> classifier = new SubclassClassifier<>();
		Map<Class<? extends Number>, ItemProcessor<?, ? extends CharSequence>> typeMap = new HashMap<>();
		typeMap.put(Integer.class, intProcessor);
		typeMap.put(Long.class, longProcessor);
		typeMap.put(Number.class, defaultProcessor);
		classifier.setTypeMap(typeMap);
		processor.setClassifier(classifier);

		assertEquals("int: 1", processor.process(1).toString());
		assertEquals("long: 2", processor.process(2L).toString());
		assertEquals("number: 3", processor.process((byte) 3).toString());
	}

}
