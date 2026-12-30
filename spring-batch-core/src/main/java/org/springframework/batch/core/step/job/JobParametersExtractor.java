/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.job;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;

/**
 * Strategy interface for translating a {@link StepExecution} into {@link JobParameters}.
 *
 * @author Dave Syer
 * @author Taeik Lim
 *
 */
@FunctionalInterface
public interface JobParametersExtractor {

	/**
	 * Extract job parameters from the step execution, for example from the execution
	 * context or other properties.
	 * @param job a {@link Job}
	 * @param stepExecution a {@link StepExecution}
	 * @return some {@link JobParameters}
	 */
	JobParameters getJobParameters(Job job, StepExecution stepExecution);

}
