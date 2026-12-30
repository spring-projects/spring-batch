/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.step.tasklet;

import org.springframework.batch.core.ExitStatus;

/**
 * Simple {@link SystemProcessExitCodeMapper} implementation that performs following
 * mapping:
 * <p>
 * 0 -&gt; ExitStatus.COMPLETED else -&gt; ExitStatus.FAILED
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class SimpleSystemProcessExitCodeMapper implements SystemProcessExitCodeMapper {

	@Override
	public ExitStatus getExitStatus(int exitCode) {
		if (exitCode == 0) {
			return ExitStatus.COMPLETED;
		}
		else {
			return ExitStatus.FAILED;
		}
	}

}
