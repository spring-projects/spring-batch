/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

import org.springframework.core.io.Resource;
import org.springframework.batch.infrastructure.item.file.MultiResourceItemReader;

/**
 * Marker interface indicating that an item should have the Spring {@link Resource} in
 * which it was read from, set on it. The canonical example is within
 * {@link MultiResourceItemReader}, which will set the current resource on any items that
 * implement this interface.
 *
 * @author Lucas Ward
 */
public interface ResourceAware {

	void setResource(Resource resource);

}
