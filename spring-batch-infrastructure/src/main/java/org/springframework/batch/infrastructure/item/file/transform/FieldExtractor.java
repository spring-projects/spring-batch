/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

/**
 * This class will convert an object to an array of its parts.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public interface FieldExtractor<T> {

	/**
	 * @param item the object that contains the information to be extracted.
	 * @return an array containing item's parts
	 */
	Object[] extract(T item);

}
