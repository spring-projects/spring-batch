/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.parameters.CompositeJobParametersValidator;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParametersValidator;

class CompositeJobParametersValidatorTests {

	private CompositeJobParametersValidator compositeJobParametersValidator;

	private final JobParameters parameters = JobParameters.EMPTY;

	@BeforeEach
	void setUp() {
		compositeJobParametersValidator = new CompositeJobParametersValidator();
	}

	@Test
	void testValidatorsCanNotBeNull() {
		compositeJobParametersValidator.setValidators(null);
		assertThrows(IllegalStateException.class, compositeJobParametersValidator::afterPropertiesSet);
	}

	@Test
	void testValidatorsCanNotBeEmpty() {
		compositeJobParametersValidator.setValidators(new ArrayList<>());
		assertThrows(IllegalStateException.class, compositeJobParametersValidator::afterPropertiesSet);
	}

	@Test
	void testDelegateIsInvoked() throws InvalidJobParametersException {
		JobParametersValidator validator = mock();
		validator.validate(parameters);
		compositeJobParametersValidator.setValidators(Arrays.asList(validator));
		compositeJobParametersValidator.validate(parameters);
	}

	@Test
	void testDelegatesAreInvoked() throws InvalidJobParametersException {
		JobParametersValidator validator = mock();
		validator.validate(parameters);
		validator.validate(parameters);
		compositeJobParametersValidator.setValidators(Arrays.asList(validator, validator));
		compositeJobParametersValidator.validate(parameters);
	}

}
