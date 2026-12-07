/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.shutdown;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Application to restart a job execution.
 *
 * @author Mahmoud Ben Hassine
 */
public class RestartJobExecutionApp {

	public static void main(String[] args) throws Exception {
		ApplicationContext context = new AnnotationConfigApplicationContext(JobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		JobRepository jobRepository = context.getBean(JobRepository.class);
		JobExecution jobExecution = jobRepository.getJobExecution(1);
		jobOperator.restart(jobExecution);
	}

}
