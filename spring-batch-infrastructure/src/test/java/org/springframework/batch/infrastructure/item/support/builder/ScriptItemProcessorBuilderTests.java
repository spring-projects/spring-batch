/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support.builder;

import java.util.ArrayList;
import java.util.List;

import javax.script.ScriptEngineFactory;
import javax.script.ScriptEngineManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.support.ScriptItemProcessor;
import org.springframework.batch.infrastructure.item.support.builder.ScriptItemProcessorBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * @author Glenn Renfro
 */
class ScriptItemProcessorBuilderTests {

	private static final List<String> availableLanguages = new ArrayList<>();

	@BeforeAll
	static void populateAvailableEngines() {
		List<ScriptEngineFactory> scriptEngineFactories = new ScriptEngineManager().getEngineFactories();

		for (ScriptEngineFactory scriptEngineFactory : scriptEngineFactories) {
			availableLanguages.addAll(scriptEngineFactory.getNames());
		}
	}

	@BeforeEach
	void setup() {
		assumeTrue(availableLanguages.contains("javascript"));
	}

	@Test
	void testScriptSource() throws Exception {
		ScriptItemProcessor<String, Object> scriptItemProcessor = new ScriptItemProcessorBuilder<String, Object>()
			.scriptSource("item.toUpperCase();")
			.language("javascript")
			.build();
		scriptItemProcessor.afterPropertiesSet();

		assertEquals("AA", scriptItemProcessor.process("aa"), "Incorrect transformed value");
	}

	@Test
	void testItemBinding() throws Exception {
		ScriptItemProcessor<String, Object> scriptItemProcessor = new ScriptItemProcessorBuilder<String, Object>()
			.scriptSource("foo.contains('World');")
			.language("javascript")
			.itemBindingVariableName("foo")
			.build();
		scriptItemProcessor.afterPropertiesSet();

		assertEquals(true, scriptItemProcessor.process("Hello World"), "Incorrect transformed value");
	}

	@Test
	void testScriptResource() throws Exception {
		Resource resource = new ClassPathResource(
				"org/springframework/batch/infrastructure/item/support/processor-test-simple.js");
		ScriptItemProcessor<String, Object> scriptItemProcessor = new ScriptItemProcessorBuilder<String, Object>()
			.scriptResource(resource)
			.build();
		scriptItemProcessor.afterPropertiesSet();

		assertEquals("BB", scriptItemProcessor.process("bb"), "Incorrect transformed value");
	}

	@Test
	void testNoScriptSourceNorResource() {
		validateExceptionMessage(new ScriptItemProcessorBuilder<>(), "scriptResource or scriptSource is required.");
	}

	@Test
	void testNoScriptSourceLanguage() {
		validateExceptionMessage(
				new ScriptItemProcessorBuilder<String, Object>().scriptSource("foo.contains('World');"),
				"language is required when using scriptSource.");

	}

	private void validateExceptionMessage(ScriptItemProcessorBuilder<String, Object> builder, String message) {
		Exception exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals(message, exception.getMessage());
	}

}
