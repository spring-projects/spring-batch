/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.timeout;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

public class LoggingItemWriter<T> implements ItemWriter<T> {

	protected Log logger = LogFactory.getLog(LoggingItemWriter.class);

	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		logger.info(items);
	}

}
