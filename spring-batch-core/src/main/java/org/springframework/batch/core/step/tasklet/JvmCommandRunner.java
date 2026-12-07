/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import java.io.File;
import java.io.IOException;

/**
 * Implementation of the {@link CommandRunner} interface that calls the standard
 * {@link Runtime#exec} method. It should be noted that there is no unit tests for this
 * class, since there is only one line of actual code, that would only be testable by
 * mocking {@link Runtime}.
 *
 * @author Stefano Cordio
 * @author Mahmoud Ben Hassine
 * @since 5.0
 */
public class JvmCommandRunner implements CommandRunner {

	/**
	 * Delegate call to {@link Runtime#exec} with the arguments provided.
	 *
	 * @see CommandRunner#exec(String[], String[], File)
	 */
	@Override
	public Process exec(String command[], String[] envp, File dir) throws IOException {
		return Runtime.getRuntime().exec(command, envp, dir);
	}

}
