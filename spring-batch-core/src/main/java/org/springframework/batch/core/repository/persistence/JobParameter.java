/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence;

/**
 * @author Mahmoud Ben Hassine
 * @since 5.2.0
 */
public record JobParameter<T>(String name, T value, String type, boolean identifying) {
}
