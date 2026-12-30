/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.multirecordtype;

import org.springframework.batch.infrastructure.item.file.transform.LineAggregator;
import org.springframework.batch.samples.domain.trade.CustomerCredit;
import org.springframework.batch.samples.domain.trade.Trade;

/**
 * @author Dan Garrette
 * @since 2.0
 */
public class DelegatingTradeLineAggregator implements LineAggregator<Object> {

	private LineAggregator<Trade> tradeLineAggregator;

	private LineAggregator<CustomerCredit> customerLineAggregator;

	@Override
	public String aggregate(Object item) {
		if (item instanceof Trade trade) {
			return this.tradeLineAggregator.aggregate(trade);
		}
		else if (item instanceof CustomerCredit customerCredit) {
			return this.customerLineAggregator.aggregate(customerCredit);
		}
		else {
			throw new RuntimeException();
		}
	}

	public void setTradeLineAggregator(LineAggregator<Trade> tradeLineAggregator) {
		this.tradeLineAggregator = tradeLineAggregator;
	}

	public void setCustomerLineAggregator(LineAggregator<CustomerCredit> customerLineAggregator) {
		this.customerLineAggregator = customerLineAggregator;
	}

}
