/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.SpringProperties;
import org.springframework.test.context.MergedContextConfiguration;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Mahmoud Ben Hassine, Alexander Arshavskiy
 */
class BatchTestContextCustomizerTests {

	private final BatchTestContextCustomizer contextCustomizer = new BatchTestContextCustomizer();

	@AfterEach
	void removeSystemProperty() {
		SpringProperties.setProperty("spring.aot.enabled", null);
	}

	@Test
	void testCustomizeContext() {
		// given
		ConfigurableApplicationContext context = new GenericApplicationContext();
		MergedContextConfiguration mergedConfig = Mockito.mock();

		// when
		this.contextCustomizer.customizeContext(context, mergedConfig);

		// then
		assertTrue(context.containsBean("jobOperatorTestUtils"));
		assertTrue(context.containsBean("jobRepositoryTestUtils"));
		assertTrue(context.containsBean("batchTestContextBeanPostProcessor"));
	}

	@Test
	void testCustomizeContext_whenBeanFactoryIsNotAnInstanceOfBeanDefinitionRegistry() {
		// given
		ConfigurableApplicationContext context = Mockito.mock();
		MergedContextConfiguration mergedConfig = Mockito.mock();

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class,
				() -> this.contextCustomizer.customizeContext(context, mergedConfig));

		// then
		assertThat(expectedException.getMessage(),
				containsString("The bean factory must be an instance of BeanDefinitionRegistry"));
	}

	@Test
	void testCustomizeContext_whenUsingAotGeneratedArtifactsBatchTestContextIsNotRegistered() {
		// given
		SpringProperties.setProperty("spring.aot.enabled", "true");
		ConfigurableApplicationContext context = new GenericApplicationContext();
		MergedContextConfiguration mergedConfig = Mockito.mock();

		// when
		this.contextCustomizer.customizeContext(context, mergedConfig);

		// then
		assertFalse(context.containsBean("jobOperatorTestUtils"));
		assertFalse(context.containsBean("jobRepositoryTestUtils"));
		assertFalse(context.containsBean("batchTestContextBeanPostProcessor"));
	}

}
