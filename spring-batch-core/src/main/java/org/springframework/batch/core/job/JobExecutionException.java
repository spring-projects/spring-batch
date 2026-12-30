/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job;

/**
 * Root of exception hierarchy for checked exceptions in job and step execution. Clients
 * of the {@link Job} should expect to have to catch and deal with these exceptions
 * because they signal a user error or an inconsistent state between the user's
 * instructions and the data.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class JobExecutionException extends Exception {

	/**
	 * Construct a {@link JobExecutionException} with a generic message.
	 * @param msg The message.
	 */
	public JobExecutionException(String msg) {
		super(msg);
	}

	/**
	 * Construct a {@link JobExecutionException} with a generic message and a cause.
	 * @param msg The message.
	 * @param cause The cause of the exception.
	 */
	public JobExecutionException(String msg, Throwable cause) {
		super(msg, cause);
	}

}
