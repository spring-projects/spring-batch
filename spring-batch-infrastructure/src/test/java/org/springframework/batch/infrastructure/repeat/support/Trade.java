/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.support;

import java.math.BigDecimal;

import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

/**
 * @author Rob Harrop
 * @author Mahmoud Ben Hassine
 */
public class Trade {

	private final String isin;

	private final long quantity;

	private final BigDecimal price;

	Trade(FieldSet fieldSet) {
		this.isin = fieldSet.readString(0);
		this.quantity = fieldSet.readLong(1);
		this.price = fieldSet.readBigDecimal(2);
	}

	public String getIsin() {
		return isin;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public long getQuantity() {
		return quantity;
	}

	@Override
	public String toString() {
		return "Trade: [isin=" + isin + ",quantity=" + quantity + ",price=" + price + "]";
	}

}
