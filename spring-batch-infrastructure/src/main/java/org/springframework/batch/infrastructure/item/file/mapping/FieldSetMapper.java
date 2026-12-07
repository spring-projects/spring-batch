/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

/**
 * Interface that is used to map data obtained from a {@link FieldSet} into an object.
 *
 * @author Tomas Slanina
 * @author Dave Syer
 *
 */
public interface FieldSetMapper<T> {

	/**
	 * Method used to map data obtained from a {@link FieldSet} into an object.
	 * @param fieldSet the {@link FieldSet} to map
	 * @return the populated object
	 * @throws BindException if there is a problem with the binding
	 */
	T mapFieldSet(FieldSet fieldSet) throws BindException;

}
