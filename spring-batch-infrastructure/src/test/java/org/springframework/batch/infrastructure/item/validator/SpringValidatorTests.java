/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.validator.SpringValidator;
import org.springframework.batch.infrastructure.item.validator.ValidationException;
import org.springframework.validation.BindException;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

/**
 * Tests for {@link SpringValidator}.
 */
class SpringValidatorTests {

	private final SpringValidator<Object> validator = new SpringValidator<>();

	@BeforeEach
	void setUp() {
		Validator mockValidator = new MockSpringValidator();
		validator.setValidator(mockValidator);
	}

	/**
	 * Validator does not know how to validate object of the given class
	 */
	@Test
	void testValidateUnsupportedType() {
		assertThrows(ValidationException.class, () -> validator.validate(1));
		// only strings are supported
	}

	/**
	 * Typical successful validation - no exception is thrown.
	 */
	@Test
	void testValidateSuccessfully() {
		validator.validate(MockSpringValidator.ACCEPT_VALUE);
	}

	/**
	 * Typical failed validation - {@link ValidationException} is thrown
	 */
	@Test
	void testValidateFailure() {
		assertThrows(ValidationException.class, () -> validator.validate(MockSpringValidator.REJECT_VALUE));
	}

	/**
	 * Typical failed validation - {@link ValidationException} is thrown
	 */
	@Test
	void testValidateFailureWithErrors() {
		ValidationException e = assertThrows(ValidationException.class,
				() -> validator.validate(MockSpringValidator.REJECT_VALUE));
		assertTrue(e.getCause() instanceof BindException);
	}

	/**
	 * Typical failed validation - message contains the item and names of invalid fields.
	 */
	@Test
	void testValidateFailureWithFields() {
		Exception expected = assertThrows(ValidationException.class,
				() -> validator.validate(MockSpringValidator.REJECT_MULTI_VALUE));
		String message = expected.getMessage();
		assertTrue(message.contains("TestBeanToString"), "message should contain the item#toString() value");
		assertTrue(message.contains("foo"), "message should contain names of the invalid fields");
		assertTrue(message.contains("bar"), "message should contain names of the invalid fields");
	}

	private static class MockSpringValidator implements Validator {

		public static final TestBean ACCEPT_VALUE = new TestBean();

		public static final TestBean REJECT_VALUE = new TestBean();

		public static final TestBean REJECT_MULTI_VALUE = new TestBean("foo", "bar");

		@Override
		public boolean supports(Class<?> clazz) {
			return clazz.isAssignableFrom(TestBean.class);
		}

		@Override
		public void validate(Object value, Errors errors) {
			if (value.equals(ACCEPT_VALUE)) {
				return; // return without adding errors
			}

			if (value.equals(REJECT_VALUE)) {
				errors.reject("bad.value");
				return;
			}
			if (value.equals(REJECT_MULTI_VALUE)) {
				errors.rejectValue("foo", "bad.value");
				errors.rejectValue("bar", "bad.value");
			}
		}

	}

	@SuppressWarnings("unused")
	private static class TestBean {

		private String foo;

		private String bar;

		public String getFoo() {
			return foo;
		}

		public String getBar() {
			return bar;
		}

		public TestBean() {
			super();
		}

		public TestBean(String foo, String bar) {
			this();
			this.foo = foo;
			this.bar = bar;
		}

		@Override
		public String toString() {
			return "TestBeanToString";
		}

	}

}
