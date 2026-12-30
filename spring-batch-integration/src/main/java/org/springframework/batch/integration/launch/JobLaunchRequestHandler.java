/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.integration.launch;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;

/**
 * Interface for handling a {@link JobLaunchRequest} and returning a {@link JobExecution}.
 *
 * @author Dave Syer
 *
 */
public interface JobLaunchRequestHandler {

	JobExecution launch(JobLaunchRequest request) throws JobExecutionException;

}