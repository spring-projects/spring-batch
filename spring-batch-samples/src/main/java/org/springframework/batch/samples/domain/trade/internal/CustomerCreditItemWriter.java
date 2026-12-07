/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.samples.domain.trade.CustomerCredit;
import org.springframework.batch.samples.domain.trade.CustomerCreditDao;

/**
 * Delegates actual writing to a custom DAO.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class CustomerCreditItemWriter implements ItemWriter<CustomerCredit> {

	private CustomerCreditDao customerCreditDao;

	/**
	 * Public setter for the {@link CustomerCreditDao}.
	 * @param customerCreditDao the {@link CustomerCreditDao} to set
	 */
	public void setCustomerCreditDao(CustomerCreditDao customerCreditDao) {
		this.customerCreditDao = customerCreditDao;
	}

	@Override
	public void write(Chunk<? extends CustomerCredit> customerCredits) throws Exception {
		for (CustomerCredit customerCredit : customerCredits) {
			customerCreditDao.writeCredit(customerCredit);
		}
	}

}
