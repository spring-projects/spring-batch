/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.ContextConfigurationAttributes;
import org.springframework.test.context.ContextCustomizer;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 */
class BatchTestContextCustomizerFactoryTests {

	private final BatchTestContextCustomizerFactory factory = new BatchTestContextCustomizerFactory();

	@ParameterizedTest
	@ValueSource(classes = { MyJobTest.class, MyJobTest.MyNestedTest.class })
	void testCreateContextCustomizer_whenAnnotationIsPresent(Class<?> testClass) {
		// given
		List<ContextConfigurationAttributes> configAttributes = Collections.emptyList();

		// when
		ContextCustomizer contextCustomizer = this.factory.createContextCustomizer(testClass, configAttributes);

		// then
		assertInstanceOf(BatchTestContextCustomizer.class, contextCustomizer);
	}

	@Test
	void testCreateContextCustomizer_whenAnnotationIsAbsent() {
		// given
		Class<?> testClass = MyOtherJobTest.class;
		List<ContextConfigurationAttributes> configAttributes = Collections.emptyList();

		// when
		ContextCustomizer contextCustomizer = this.factory.createContextCustomizer(testClass, configAttributes);

		// then
		assertNull(contextCustomizer);
	}

	@SpringBatchTest
	private static class MyJobTest {

		@Nested
		class MyNestedTest {

		}

	}

	private static class MyOtherJobTest {

	}

}
