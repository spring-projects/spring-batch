/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.domain.trade.CustomerCredit;

/**
 * @author Dan Garrette
 * @since 2.0
 */
public class CustomerCreditFieldSetMapper implements FieldSetMapper<CustomerCredit> {

	public static final int ID_COLUMN = 0;

	public static final int NAME_COLUMN = 1;

	public static final int CREDIT_COLUMN = 2;

	@Override
	public CustomerCredit mapFieldSet(FieldSet fieldSet) {
		CustomerCredit trade = new CustomerCredit();
		trade.setId(fieldSet.readInt(ID_COLUMN));
		trade.setName(fieldSet.readString(NAME_COLUMN));
		trade.setCredit(fieldSet.readBigDecimal(CREDIT_COLUMN));

		return trade;
	}

}
