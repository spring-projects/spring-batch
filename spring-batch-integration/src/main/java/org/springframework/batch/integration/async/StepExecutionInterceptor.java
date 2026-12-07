/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.async;

import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.ChannelInterceptor;

/**
 * A {@link ChannelInterceptor} that adds the current {@link StepExecution} (if there is
 * one) as a header to the message. Downstream asynchronous handlers can then take
 * advantage of the step context without needing to be step scoped, which is a problem for
 * handlers executing in another thread because the scope context is not available.
 *
 * @author Dave Syer
 *
 */
public class StepExecutionInterceptor implements ChannelInterceptor {

	/**
	 * The name of the header
	 */
	public static final String STEP_EXECUTION = "stepExecution";

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StepContext context = StepSynchronizationManager.getContext();
		if (context == null) {
			return message;
		}
		return MessageBuilder.fromMessage(message).setHeader(STEP_EXECUTION, context.getStepExecution()).build();
	}

}
