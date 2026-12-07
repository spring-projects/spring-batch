/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemStream;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.core.io.Resource;

/**
 * Interface for {@link ItemReader}s that implement {@link ItemStream} and read input from
 * {@link Resource}.
 *
 * @author Robert Kasanicky
 */
public interface ResourceAwareItemReaderItemStream<T> extends ItemStreamReader<T> {

	void setResource(Resource resource);

}
