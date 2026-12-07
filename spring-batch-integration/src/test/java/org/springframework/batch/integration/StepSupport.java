/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration;

import org.springframework.batch.core.job.JobInterruptedException;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class StepSupport implements Step {

	private final String name;

	private int startLimit = 1;

	/**
	 * @param name the step name
	 */
	public StepSupport(String name) {
		super();
		this.name = name;
	}

	@Override
	public void execute(StepExecution stepExecution) throws JobInterruptedException {
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public int getStartLimit() {
		return startLimit;
	}

	/**
	 * Public setter for the startLimit.
	 * @param startLimit the startLimit to set
	 */
	public void setStartLimit(int startLimit) {
		this.startLimit = startLimit;
	}

}
