/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.domain.trade.Trade;

public class TradeFieldSetMapper implements FieldSetMapper<Trade> {

	public static final int ISIN_COLUMN = 0;

	public static final int QUANTITY_COLUMN = 1;

	public static final int PRICE_COLUMN = 2;

	public static final int CUSTOMER_COLUMN = 3;

	@Override
	public Trade mapFieldSet(FieldSet fieldSet) {

		Trade trade = new Trade();
		trade.setIsin(fieldSet.readString(ISIN_COLUMN));
		trade.setQuantity(fieldSet.readLong(QUANTITY_COLUMN));
		trade.setPrice(fieldSet.readBigDecimal(PRICE_COLUMN));
		trade.setCustomer(fieldSet.readString(CUSTOMER_COLUMN));

		return trade;
	}

}
