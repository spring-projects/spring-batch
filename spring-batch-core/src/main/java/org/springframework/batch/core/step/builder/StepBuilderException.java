/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.builder;

/**
 * Utility exception thrown by builders when they encounter unexpected checked exceptions.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.2
 */
public class StepBuilderException extends RuntimeException {

	public StepBuilderException(String message, Throwable cause) {
		super(message, cause);
	}

	public StepBuilderException(Exception e) {
		super(e);
	}

}
