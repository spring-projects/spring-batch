/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.json;

/**
 * Strategy interface to unmarshal a json representation into an object. It is the
 * counterpart of {@link JsonObjectMarshaller}. Implementations are expected to be given a
 * valid json object.
 *
 * @param <T> type of objects to unmarshal
 * @author Mahmoud Ben Hassine
 * @since 6.1
 */
@FunctionalInterface
public interface JsonObjectUnmarshaller<T> {

	/**
	 * Unmarshal a json representation into an object.
	 * @param json the json representation of the object
	 * @return the unmarshalled object
	 */
	T unmarshal(String json);

}
