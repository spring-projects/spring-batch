/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository;

import java.util.Map;

import org.springframework.core.serializer.Deserializer;
import org.springframework.core.serializer.Serializer;

/**
 * A composite interface that combines both serialization and deserialization of an
 * execution context into a single implementation. Implementations of this interface are
 * used to serialize the execution context for persistence during the execution of a job.
 *
 * @author Michael Minella
 * @since 2.2
 * @see Serializer
 * @see Deserializer
 */
public interface ExecutionContextSerializer extends Serializer<Map<String, Object>>, Deserializer<Map<String, Object>> {

}
