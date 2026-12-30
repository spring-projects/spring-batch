/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

/**
 * Pass through {@link FieldSetMapper} useful for passing a {@link FieldSet} back directly
 * rather than a mapped object.
 *
 * @author Lucas Ward
 *
 */
public class PassThroughFieldSetMapper implements FieldSetMapper<FieldSet> {

	@Override
	public FieldSet mapFieldSet(FieldSet fs) {
		return fs;
	}

}
