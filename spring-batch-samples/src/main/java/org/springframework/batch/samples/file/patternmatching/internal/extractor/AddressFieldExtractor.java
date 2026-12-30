/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.file.patternmatching.internal.extractor;

import org.springframework.batch.infrastructure.item.file.transform.FieldExtractor;
import org.springframework.batch.samples.file.patternmatching.Address;
import org.springframework.batch.samples.file.patternmatching.Order;

/**
 * @author Dan Garrette
 * @since 2.0.1
 */
public class AddressFieldExtractor implements FieldExtractor<Order> {

	@Override
	public Object[] extract(Order order) {
		Address address = order.getBillingAddress();
		return new Object[] { "ADDRESS:", address.getAddrLine1(), address.getCity(), address.getZipCode() };
	}

}
