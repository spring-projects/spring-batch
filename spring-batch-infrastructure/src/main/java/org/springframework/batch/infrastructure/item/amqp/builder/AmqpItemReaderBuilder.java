/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.amqp.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.batch.infrastructure.item.amqp.AmqpItemReader;
import org.springframework.util.Assert;

/**
 * A builder implementation for the {@link AmqpItemReader}
 *
 * @author Glenn Renfro
 * @author Stefano Cordio
 * @since 4.0
 * @see AmqpItemReader
 */
public class AmqpItemReaderBuilder<T> {

	private @Nullable AmqpTemplate amqpTemplate;

	private @Nullable Class<? extends T> itemType;

	/**
	 * Establish the amqpTemplate to be used by the AmqpItemReader.
	 * @param amqpTemplate the template to be used.
	 * @return this instance for method chaining
	 * @see AmqpItemReader#AmqpItemReader(AmqpTemplate)
	 */
	public AmqpItemReaderBuilder<T> amqpTemplate(AmqpTemplate amqpTemplate) {
		this.amqpTemplate = amqpTemplate;

		return this;
	}

	/**
	 * Establish the itemType for the reader.
	 * @param itemType class type that will be returned by the reader.
	 * @return this instance for method chaining.
	 * @see AmqpItemReader#setItemType(Class)
	 */
	public AmqpItemReaderBuilder<T> itemType(Class<? extends T> itemType) {
		this.itemType = itemType;

		return this;
	}

	/**
	 * Validates and builds a {@link AmqpItemReader}.
	 * @return a {@link AmqpItemReader}
	 */
	public AmqpItemReader<T> build() {
		Assert.notNull(this.amqpTemplate, "amqpTemplate is required.");

		AmqpItemReader<T> reader = new AmqpItemReader<>(this.amqpTemplate);
		if (this.itemType != null) {
			reader.setItemType(this.itemType);
		}

		return reader;
	}

}
