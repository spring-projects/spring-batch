/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.amqp;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/**
 * <p>
 * Simple producer class that sends {@link String} messages to the configured queue to be
 * processed.
 * </p>
 */
public final class AmqpMessageProducer {

	private AmqpMessageProducer() {
	}

	private static final int SEND_MESSAGE_COUNT = 10;

	private static final String[] BEAN_CONFIG = {
			"classpath:org/springframework/batch/samples/amqp/job/rabbitmq-beans.xml" };

	public static void main(String[] args) {
		ApplicationContext applicationContext = new ClassPathXmlApplicationContext(BEAN_CONFIG);
		AmqpTemplate amqpTemplate = applicationContext.getBean("inboundAmqpTemplate", RabbitTemplate.class);

		for (int i = 0; i < SEND_MESSAGE_COUNT; i++) {
			amqpTemplate.convertAndSend("foo message: " + i);
		}

		((ConfigurableApplicationContext) applicationContext).close();
	}

}
