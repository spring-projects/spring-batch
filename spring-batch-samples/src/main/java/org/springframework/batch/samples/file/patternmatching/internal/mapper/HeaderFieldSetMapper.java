/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal.mapper;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.samples.file.patternmatching.Order;

public class HeaderFieldSetMapper implements FieldSetMapper<Order> {

	public static final String ORDER_ID_COLUMN = "ORDER_ID";

	public static final String ORDER_DATE_COLUMN = "ORDER_DATE";

	@Override
	public Order mapFieldSet(FieldSet fieldSet) {
		Order order = new Order();
		order.setOrderId(fieldSet.readLong(ORDER_ID_COLUMN));
		order.setOrderDate(fieldSet.readDate(ORDER_DATE_COLUMN));

		return order;
	}

}
