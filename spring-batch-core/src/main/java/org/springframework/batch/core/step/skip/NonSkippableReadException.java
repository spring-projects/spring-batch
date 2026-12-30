/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.skip;

/**
 * Fatal exception to be thrown when a read operation could not be skipped.
 * 
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * 
 */
public class NonSkippableReadException extends SkipException {

	public NonSkippableReadException(String msg, Throwable cause) {
		super(msg, cause);
	}

}
