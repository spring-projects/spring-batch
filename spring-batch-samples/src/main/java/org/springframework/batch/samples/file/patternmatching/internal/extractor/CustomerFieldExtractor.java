/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.file.patternmatching.internal.extractor;

import org.springframework.batch.infrastructure.item.file.transform.FieldExtractor;
import org.springframework.batch.samples.file.patternmatching.Customer;
import org.springframework.batch.samples.file.patternmatching.Order;

/**
 * @author Dan Garrette
 * @since 2.0.1
 */
public class CustomerFieldExtractor implements FieldExtractor<Order> {

	@Override
	public Object[] extract(Order order) {
		Customer customer = order.getCustomer();
		return new Object[] { "CUSTOMER:", customer.getRegistrationId(), emptyIfNull(customer.getFirstName()),
				emptyIfNull(customer.getMiddleName()), emptyIfNull(customer.getLastName()) };
	}

	private String emptyIfNull(String s) {
		return s != null ? s : "";
	}

}
