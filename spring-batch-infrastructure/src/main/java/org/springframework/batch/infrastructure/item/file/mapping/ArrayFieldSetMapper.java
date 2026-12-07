/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

/**
 * A basic array mapper, returning the values backing a fieldset. Useful for reading the
 * Strings resulting from the line tokenizer without having to deal with a
 * {@link FieldSet} object.
 *
 * @author Costin Leau
 */
public class ArrayFieldSetMapper implements FieldSetMapper<String[]> {

	@Override
	public String[] mapFieldSet(FieldSet fieldSet) throws BindException {
		return fieldSet.getValues();
	}

}
