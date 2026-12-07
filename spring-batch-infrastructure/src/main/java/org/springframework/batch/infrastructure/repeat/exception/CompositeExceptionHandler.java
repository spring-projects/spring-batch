/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.exception;

import java.util.Arrays;

import org.springframework.batch.infrastructure.repeat.RepeatContext;

/**
 * Composite {@link ExceptionHandler} that loops though a list of delegates.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeExceptionHandler implements ExceptionHandler {

	private ExceptionHandler[] handlers = new ExceptionHandler[0];

	public void setHandlers(ExceptionHandler[] handlers) {
		this.handlers = Arrays.asList(handlers).toArray(new ExceptionHandler[handlers.length]);
	}

	/**
	 * Iterate over the handlers delegating the call to each in turn. The chain ends if an
	 * exception is thrown.
	 *
	 * @see ExceptionHandler#handleException(RepeatContext, Throwable)
	 */
	@Override
	public void handleException(RepeatContext context, Throwable throwable) throws Throwable {
		for (ExceptionHandler handler : handlers) {
			handler.handleException(context, throwable);
		}
	}

}
