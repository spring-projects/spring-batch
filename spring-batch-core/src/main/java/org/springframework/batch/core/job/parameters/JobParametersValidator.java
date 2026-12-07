/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.parameters;

import org.springframework.batch.core.job.Job;

/**
 * Strategy interface for a {@link Job} to use in validating its parameters for an
 * execution.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 *
 */
@FunctionalInterface
public interface JobParametersValidator {

	/**
	 * Check that the parameters meet whatever requirements are appropriate, and throw an
	 * exception if not.
	 * @param parameters some {@link JobParameters}
	 * @throws InvalidJobParametersException if the parameters are invalid
	 */
	void validate(JobParameters parameters) throws InvalidJobParametersException;

}
