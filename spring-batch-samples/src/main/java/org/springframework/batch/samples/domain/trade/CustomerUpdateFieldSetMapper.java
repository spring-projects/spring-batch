/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

import java.math.BigDecimal;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

/**
 * {@link FieldSetMapper} for mapping to a {@link CustomerUpdate}.
 * 
 * @author Lucas Ward
 * 
 */
public class CustomerUpdateFieldSetMapper implements FieldSetMapper<CustomerUpdate> {

	@Override
	public @Nullable CustomerUpdate mapFieldSet(FieldSet fs) {

		if (fs == null) {
			return null;
		}

		CustomerOperation operation = CustomerOperation.fromCode(fs.readChar(0));
		String name = fs.readString(1);
		BigDecimal credit = fs.readBigDecimal(2);

		return new CustomerUpdate(operation, name, credit);

	}

}
