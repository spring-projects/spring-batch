/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.exception;

import org.springframework.batch.infrastructure.repeat.RepeatContext;

/**
 * Default implementation of {@link ExceptionHandler} - just re-throws the exception it
 * encounters.
 *
 * @author Dave Syer
 *
 */
public class DefaultExceptionHandler implements ExceptionHandler {

	/**
	 * Re-throw the throwable.
	 *
	 * @see ExceptionHandler#handleException(RepeatContext, Throwable)
	 */
	@Override
	public void handleException(RepeatContext context, Throwable throwable) throws Throwable {
		throw throwable;
	}

}
