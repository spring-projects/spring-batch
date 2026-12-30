/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

/**
 * Strategy interface to marshal an object into a json representation. Implementations are
 * required to return a valid json object.
 *
 * @param <T> type of objects to marshal
 * @author Mahmoud Ben Hassine
 * @since 4.1
 */
public interface JsonObjectMarshaller<T> {

	/**
	 * Marshal an object into a json representation.
	 * @param object to marshal
	 * @return json representation fo the object
	 */
	String marshal(T object);

}
