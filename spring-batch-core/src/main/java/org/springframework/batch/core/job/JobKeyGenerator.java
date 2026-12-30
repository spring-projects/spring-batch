/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job;

import org.springframework.batch.core.job.parameters.JobParameters;

/**
 * Strategy interface for the generation of the key used in identifying unique
 * {@link JobInstance} objects.
 *
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 * @since 2.2
 */
@FunctionalInterface
public interface JobKeyGenerator {

	/**
	 * Method to generate the unique key used to identify a job instance.
	 * @param source Source information used to generate the key (must not be
	 * {@code null}).
	 * @return a unique string identifying the job based on the information supplied.
	 */
	String generateKey(JobParameters source);

}
