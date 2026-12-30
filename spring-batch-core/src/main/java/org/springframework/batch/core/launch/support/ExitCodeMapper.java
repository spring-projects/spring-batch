/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.launch.support;

/**
 *
 * This interface should be implemented when an environment calling the batch framework
 * has specific requirements regarding the operating system process return status.
 *
 * @author Stijn Maller
 * @author Lucas Ward
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public interface ExitCodeMapper {

	int JVM_EXITCODE_COMPLETED = 0;

	int JVM_EXITCODE_GENERIC_ERROR = 1;

	int JVM_EXITCODE_JOB_ERROR = 2;

	String NO_SUCH_JOB = "NO_SUCH_JOB";

	String JOB_NOT_PROVIDED = "JOB_NOT_PROVIDED";

	/**
	 * Convert the exit code from String into an integer that the calling environment as
	 * an operating system can interpret as an exit status.
	 * @param exitCode The exit code which is used internally.
	 * @return The corresponding exit status as known by the calling environment.
	 */
	int intValue(String exitCode);

}
