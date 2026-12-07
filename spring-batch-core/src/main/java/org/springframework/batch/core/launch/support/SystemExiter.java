/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.jspecify.annotations.NullUnmarked;

/**
 * Interface for exiting the JVM. This abstraction is only useful in order to allow
 * classes that make System.exit calls to be testable, since calling System.exit during a
 * unit test would cause the entire jvm to finish.
 *
 * @author Lucas Ward
 * @deprecated since 6.0 with no replacement. Scheduled for removal in 6.2 or later.
 */
@NullUnmarked
@Deprecated(since = "6.0", forRemoval = true)
public interface SystemExiter {

	/**
	 * Terminate the currently running Java Virtual Machine.
	 * @param status exit status.
	 * @see System#exit(int)
	 */
	void exit(int status);

}
