/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence;

import java.util.Map;

/**
 * @author Mahmoud Ben Hassine
 * @since 5.2.0
 */
public record ExecutionContext(Map<String, Object> map, boolean dirty) {
}
