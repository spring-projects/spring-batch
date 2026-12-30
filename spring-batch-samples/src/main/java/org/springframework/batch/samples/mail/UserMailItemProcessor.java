/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.mail;

import java.util.Date;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import org.jspecify.annotations.Nullable;
import org.springframework.mail.SimpleMailMessage;

/**
 * @author Dan Garrette
 * @author Dave Syer
 * @since 2.1
 */
public class UserMailItemProcessor implements ItemProcessor<User, SimpleMailMessage> {

	/**
	 * @see ItemProcessor#process(java.lang.Object)
	 */
	@Override
	public @Nullable SimpleMailMessage process(User user) throws Exception {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(user.getEmail());
		message.setFrom("communications@thecompany.com");
		message.setSubject(user.getName() + "'s Account Info");
		message.setSentDate(new Date());
		message.setText("Hello " + user.getName());
		return message;
	}

}
