/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.item;

import org.jspecify.annotations.NullUnmarked;

/**
 * Fatal exception to be thrown when a rollback must be forced, typically after catching
 * an exception that otherwise would not cause a rollback.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 7.0.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public class ForceRollbackForWriteSkipException extends RuntimeException {

	public ForceRollbackForWriteSkipException(String msg, Throwable cause) {
		super(msg, cause);
	}

}
