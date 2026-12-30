/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.parameters;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecutionException;

/**
 * Exception for {@link Job} to signal that some {@link JobParameters} are invalid.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class InvalidJobParametersException extends JobExecutionException {

	/**
	 * Constructor that sets the message for the exception.
	 * @param msg The {@link String} message for the {@link Exception}.
	 */
	public InvalidJobParametersException(String msg) {
		super(msg);
	}

}
