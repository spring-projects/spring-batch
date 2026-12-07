/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

/**
 * Interface used to create string representing object.
 *
 * @author Dave Syer
 */
public interface LineAggregator<T> {

	/**
	 * Create a string from the value provided.
	 * @param item values to be converted
	 * @return string
	 */
	String aggregate(T item);

}
