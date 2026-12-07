/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.batch.infrastructure.item.amqp.AmqpItemWriter;
import org.springframework.util.Assert;

/**
 * A builder implementation for the {@link AmqpItemWriter}
 *
 * @author Glenn Renfro
 * @author Stefano Cordio
 * @since 4.0
 * @see AmqpItemWriter
 */
public class AmqpItemWriterBuilder<T> {

	private @Nullable AmqpTemplate amqpTemplate;

	/**
	 * Establish the amqpTemplate to be used by the AmqpItemWriter.
	 * @param amqpTemplate the template to be used.
	 * @return this instance for method chaining
	 * @see AmqpItemWriter#AmqpItemWriter(AmqpTemplate)
	 */
	public AmqpItemWriterBuilder<T> amqpTemplate(AmqpTemplate amqpTemplate) {
		this.amqpTemplate = amqpTemplate;

		return this;
	}

	/**
	 * Validates and builds a {@link AmqpItemWriter}.
	 * @return a {@link AmqpItemWriter}
	 */
	public AmqpItemWriter<T> build() {
		Assert.notNull(this.amqpTemplate, "amqpTemplate is required.");

		return new AmqpItemWriter<>(this.amqpTemplate);
	}

}
