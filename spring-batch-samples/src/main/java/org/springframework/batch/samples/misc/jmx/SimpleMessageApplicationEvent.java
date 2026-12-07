/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.misc.jmx;

import org.springframework.context.ApplicationEvent;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
@SuppressWarnings("serial")
public class SimpleMessageApplicationEvent extends ApplicationEvent {

	private final String message;

	public SimpleMessageApplicationEvent(Object source, String message) {
		super(source);
		this.message = message;
	}

	@Override
	public String toString() {
		return "message=[" + message + "], " + super.toString();
	}

}