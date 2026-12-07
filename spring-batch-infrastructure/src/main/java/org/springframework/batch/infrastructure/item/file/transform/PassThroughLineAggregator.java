/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

/**
 * A {@link LineAggregator} implementation that simply calls {@link Object#toString()} on
 * the given object
 *
 */
public class PassThroughLineAggregator<T> implements LineAggregator<T> {

	/**
	 * Simply convert to a String with toString().
	 *
	 * @see LineAggregator#aggregate(java.lang.Object)
	 */
	@Override
	public String aggregate(T item) {
		return item.toString();
	}

}
