/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.validator;

/**
 * Interface used to validate objects.
 *
 * @author tomas.slanina
 *
 */
public interface Validator<T> {

	/**
	 * Method used to validate if the value is valid.
	 * @param value object to be validated
	 * @throws ValidationException if value is not valid.
	 */
	void validate(T value) throws ValidationException;

}
