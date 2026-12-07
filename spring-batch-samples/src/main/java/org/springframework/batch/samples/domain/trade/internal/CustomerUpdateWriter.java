/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.samples.domain.trade.CustomerDebit;
import org.springframework.batch.samples.domain.trade.CustomerDebitDao;
import org.springframework.batch.samples.domain.trade.Trade;

/**
 * Transforms Trade to a CustomerDebit and asks DAO delegate to write the result.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class CustomerUpdateWriter implements ItemWriter<Trade> {

	private CustomerDebitDao dao;

	@Override
	public void write(Chunk<? extends Trade> trades) {
		for (Trade trade : trades) {
			CustomerDebit customerDebit = new CustomerDebit();
			customerDebit.setName(trade.getCustomer());
			customerDebit.setDebit(trade.getPrice());
			dao.write(customerDebit);
		}
	}

	public void setDao(CustomerDebitDao outputSource) {
		this.dao = outputSource;
	}

}
