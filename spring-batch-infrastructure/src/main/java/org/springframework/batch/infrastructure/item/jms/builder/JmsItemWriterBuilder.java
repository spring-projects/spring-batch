/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.jms.builder;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.jms.JmsItemWriter;
import org.springframework.jms.core.JmsOperations;
import org.springframework.util.Assert;

/**
 * Creates a fully qualified JmsItemWriter.
 *
 * @author Glenn Renfro
 * @since 4.0
 */
public class JmsItemWriterBuilder<T> {

	private @Nullable JmsOperations jmsTemplate;

	/**
	 * Establish the JMS template that will be used by the {@link JmsItemWriter}.
	 * @param jmsTemplate a {@link JmsOperations} instance
	 * @return this instance for method chaining.
	 * @see JmsItemWriter#setJmsTemplate(JmsOperations)
	 */
	public JmsItemWriterBuilder<T> jmsTemplate(JmsOperations jmsTemplate) {
		this.jmsTemplate = jmsTemplate;

		return this;
	}

	/**
	 * Returns a fully constructed {@link JmsItemWriter}.
	 * @return a new {@link JmsItemWriter}
	 */
	public JmsItemWriter<T> build() {
		Assert.notNull(this.jmsTemplate, "jmsTemplate is required.");

		return new JmsItemWriter<>(this.jmsTemplate);
	}

}
