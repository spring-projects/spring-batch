/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public class CustomerUpdateWriter implements ItemWriter<CustomerUpdate> {

	private CustomerDao customerDao;

	@Override
	public void write(Chunk<? extends CustomerUpdate> items) throws Exception {
		for (CustomerUpdate customerUpdate : items) {
			if (customerUpdate.getOperation() == CustomerOperation.ADD) {
				customerDao.insertCustomer(customerUpdate.getCustomerName(), customerUpdate.getCredit());
			}
			else if (customerUpdate.getOperation() == CustomerOperation.UPDATE) {
				customerDao.updateCustomer(customerUpdate.getCustomerName(), customerUpdate.getCredit());
			}
		}

		// flush and/or clear resources
	}

	public void setCustomerDao(CustomerDao customerDao) {
		this.customerDao = customerDao;
	}

}
