/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.file.patternmatching.internal.extractor;

import java.text.SimpleDateFormat;

import org.springframework.batch.infrastructure.item.file.transform.FieldExtractor;
import org.springframework.batch.samples.file.patternmatching.Order;

/**
 * @author Dan Garrette
 * @author Mahmoud Ben Hassine
 * @since 2.0.1
 */
public class HeaderFieldExtractor implements FieldExtractor<Order> {

	private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");

	@Override
	public Object[] extract(Order order) {
		return new Object[] { "BEGIN_ORDER:", order.getOrderId(), dateFormat.format(order.getOrderDate()) };
	}

}
