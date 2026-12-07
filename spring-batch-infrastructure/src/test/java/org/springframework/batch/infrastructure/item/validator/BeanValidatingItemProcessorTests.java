/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

import jakarta.validation.constraints.NotEmpty;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.validator.BeanValidatingItemProcessor;
import org.springframework.batch.infrastructure.item.validator.ValidationException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Mahmoud Ben Hassine
 */
class BeanValidatingItemProcessorTests {

	@Test
	void testValidObjectValidation() throws Exception {
		// given
		BeanValidatingItemProcessor<Foo> validatingItemProcessor = new BeanValidatingItemProcessor<>();
		validatingItemProcessor.afterPropertiesSet();
		Foo foo = new Foo("foo");

		// when
		Foo processed = validatingItemProcessor.process(foo);

		// then
		assertNotNull(processed);
	}

	@Test
	void testInvalidObjectValidation() throws Exception {
		// given
		BeanValidatingItemProcessor<Foo> validatingItemProcessor = new BeanValidatingItemProcessor<>();
		validatingItemProcessor.afterPropertiesSet();
		Foo foo = new Foo("");

		// when/then
		assertThrows(ValidationException.class, () -> validatingItemProcessor.process(foo));
	}

	private static class Foo {

		@NotEmpty
		private String name;

		public Foo(String name) {
			this.name = name;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

	}

}
