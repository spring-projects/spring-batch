/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.jspecify.annotations.NullUnmarked;

/**
 * Implementation of the {@link SystemExiter} interface that calls the standards
 * System.exit method. It should be noted that there will be no unit tests for this class,
 * since there is only one line of actual code, that would only be testable by mocking
 * System or Runtime.
 *
 * @author Lucas Ward
 * @author Dave Syer
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 6.2 or later.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public class JvmSystemExiter implements SystemExiter {

	/**
	 * Delegate call to System.exit() with the argument provided. This should only be used
	 * in a scenario where a particular status needs to be returned to a Batch scheduler.
	 *
	 * @see org.springframework.batch.core.launch.support.SystemExiter#exit(int)
	 */
	@Override
	public void exit(int status) {
		System.exit(status);
	}

}
