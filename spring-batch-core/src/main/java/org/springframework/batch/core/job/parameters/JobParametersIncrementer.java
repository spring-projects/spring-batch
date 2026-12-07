/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.parameters;

/**
 * Interface for obtaining the next {@link JobParameters} object in a sequence.
 *
 * @author Dave Syer
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 * @since 2.0
 */
@FunctionalInterface
public interface JobParametersIncrementer {

	/**
	 * Increments the provided parameters. If the input is empty, this method should
	 * return a bootstrap or initial value to be used on the first instance of a job.
	 * @param parameters the last value used
	 * @return the next value to use (never {@code null})
	 */
	JobParameters getNext(JobParameters parameters);

}
