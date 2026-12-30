/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching.internal;

import java.util.Map;

import org.springframework.batch.infrastructure.item.file.transform.LineAggregator;
import org.springframework.batch.samples.file.patternmatching.LineItem;
import org.springframework.batch.samples.file.patternmatching.Order;

/**
 * Converts <code>Order</code> object to a list of strings.
 *
 * @author Dave Syer
 * @author Dan Garrette
 * @author Yanming Zhou
 */
public class OrderLineAggregator implements LineAggregator<Order> {

	private static final String LINE_SEPARATOR = System.lineSeparator();

	private Map<String, LineAggregator<Object>> aggregators;

	@Override
	public String aggregate(Order order) {
		StringBuilder result = new StringBuilder();

		result.append(aggregators.get("header").aggregate(order)).append(LINE_SEPARATOR);
		result.append(aggregators.get("customer").aggregate(order)).append(LINE_SEPARATOR);
		result.append(aggregators.get("address").aggregate(order)).append(LINE_SEPARATOR);
		result.append(aggregators.get("billing").aggregate(order)).append(LINE_SEPARATOR);

		for (LineItem lineItem : order.getLineItems()) {
			result.append(aggregators.get("item").aggregate(lineItem)).append(LINE_SEPARATOR);
		}

		result.append(aggregators.get("footer").aggregate(order));

		return result.toString();
	}

	/**
	 * Set aggregators for all types of lines in the output file
	 * @param aggregators Map of LineAggregators used to map the various record types for
	 * each order
	 */
	public void setAggregators(Map<String, LineAggregator<Object>> aggregators) {
		this.aggregators = aggregators;
	}

}
