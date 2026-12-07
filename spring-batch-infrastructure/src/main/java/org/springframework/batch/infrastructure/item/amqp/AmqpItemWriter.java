/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.util.Assert;

/**
 * <p>
 * AMQP {@link ItemWriter} implementation using an {@link AmqpTemplate} to send messages.
 * Messages will be sent to the nameless exchange if not specified on the provided
 * {@link AmqpTemplate}.
 * </p>
 *
 * <p>
 * This writer is thread-safe as long as the delegate <code>AmqpTemplate</code>
 * implementation is thread-safe.
 * </p>
 *
 * @author Chris Schaefer
 * @author Mahmoud Ben Hassine
 */
public class AmqpItemWriter<T> implements ItemWriter<T> {

	private final AmqpTemplate amqpTemplate;

	private final Log log = LogFactory.getLog(getClass());

	public AmqpItemWriter(AmqpTemplate amqpTemplate) {
		Assert.notNull(amqpTemplate, "AmqpTemplate must not be null");

		this.amqpTemplate = amqpTemplate;
	}

	@Override
	public void write(Chunk<? extends T> items) throws Exception {
		if (log.isDebugEnabled()) {
			log.debug("Writing to AMQP with " + items.size() + " items.");
		}

		for (T item : items) {
			amqpTemplate.convertAndSend(item);
		}
	}

}
