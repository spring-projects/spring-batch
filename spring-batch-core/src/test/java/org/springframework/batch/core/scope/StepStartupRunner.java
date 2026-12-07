/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.InitializingBean;

public class StepStartupRunner implements InitializingBean {

	private Step step;

	public void setStep(Step step) {
		this.step = step;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		StepExecution stepExecution = new StepExecution(0L, "step",
				new JobExecution(1L, new JobInstance(1L, "job"), new JobParameters()));
		step.execute(stepExecution);
		// expect no errors
	}

}
