/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.validator;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.validator.ValidatingItemProcessor;
import org.springframework.batch.infrastructure.item.validator.ValidationException;
import org.springframework.batch.infrastructure.item.validator.Validator;

/**
 * Tests for {@link ValidatingItemProcessor}.
 */
class ValidatingItemProcessorTests {

	@SuppressWarnings("unchecked")
	private final Validator<String> validator = mock();

	private static final String ITEM = "item";

	@Test
	void testSuccessfulValidation() {

		ValidatingItemProcessor<String> tested = new ValidatingItemProcessor<>(validator);

		validator.validate(ITEM);

		assertSame(ITEM, tested.process(ITEM));
	}

	@Test
	void testFailedValidation() {

		ValidatingItemProcessor<String> tested = new ValidatingItemProcessor<>(validator);

		assertThrows(ValidationException.class, () -> processFailedValidation(tested));
	}

	@Test
	void testFailedValidation_Filter() {

		ValidatingItemProcessor<String> tested = new ValidatingItemProcessor<>(validator);
		tested.setFilter(true);

		assertNull(processFailedValidation(tested));
	}

	private String processFailedValidation(ValidatingItemProcessor<String> tested) {
		validator.validate(ITEM);
		when(validator).thenThrow(new ValidationException("invalid item"));

		return tested.process(ITEM);
	}

}
