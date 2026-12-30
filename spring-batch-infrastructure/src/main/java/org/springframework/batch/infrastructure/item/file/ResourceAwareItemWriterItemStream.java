/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import org.springframework.batch.infrastructure.item.ItemStream;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.core.io.WritableResource;

/**
 * Interface for {@link ItemWriter}s that implement {@link ItemStream} and write output to
 * {@link WritableResource}.
 *
 * @author Robert Kasanicky
 */
public interface ResourceAwareItemWriterItemStream<T> extends ItemStreamWriter<T> {

	void setResource(WritableResource resource);

}
