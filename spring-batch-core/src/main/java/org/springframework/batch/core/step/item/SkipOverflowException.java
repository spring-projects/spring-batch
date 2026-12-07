/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.item;

import org.jspecify.annotations.NullUnmarked;

import org.springframework.batch.core.step.skip.SkipException;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 7.0.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public class SkipOverflowException extends SkipException {

	/**
	 * @param msg the message for the user
	 */
	public SkipOverflowException(String msg) {
		super(msg);
	}

}
