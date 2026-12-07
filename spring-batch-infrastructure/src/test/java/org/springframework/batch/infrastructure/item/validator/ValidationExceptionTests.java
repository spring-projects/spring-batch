/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

import org.springframework.batch.infrastructure.common.AbstractExceptionTests;
import org.springframework.batch.infrastructure.item.validator.ValidationException;

class ValidationExceptionTests extends AbstractExceptionTests {

	@Override
	protected Exception getException(String msg) {
		return new ValidationException(msg);
	}

	@Override
	protected Exception getException(String msg, Throwable t) {
		return new ValidationException(msg, t);
	}

}
