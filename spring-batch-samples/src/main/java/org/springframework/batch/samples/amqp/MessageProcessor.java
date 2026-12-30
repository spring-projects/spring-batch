/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.amqp;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.util.Date;

import org.jspecify.annotations.Nullable;

/**
 * <p>
 * Simple {@link ItemProcessor} implementation to append a "processed on" {@link Date} to
 * a received message.
 * </p>
 */
public class MessageProcessor implements ItemProcessor<String, String> {

	@Override
	public @Nullable String process(String message) throws Exception {
		return "Message: \"" + message + "\" processed on: " + new Date();
	}

}
