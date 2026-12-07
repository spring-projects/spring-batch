/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.step;

import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.AbstractStep;
import org.springframework.util.Assert;

/**
 * Provides a wrapper for an existing {@link Step}, delegating execution to it, but
 * serving all other operations locally.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class DelegateStep extends AbstractStep {

	private Step delegate;

	/**
	 * Create a new instance of a {@link DelegateStep} with the given job repository.
	 * @param jobRepository the job repository to use. Must not be null.
	 * @since 6.0
	 */
	public DelegateStep(JobRepository jobRepository) {
		super(jobRepository);
	}

	/**
	 * @param delegate the delegate to set
	 */
	public void setDelegate(Step delegate) {
		this.delegate = delegate;
	}

	/**
	 * Check mandatory properties (delegate).
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.state(delegate != null, "A delegate Step must be provided");
		super.afterPropertiesSet();
	}

	@Override
	protected void doExecute(StepExecution stepExecution) throws Exception {
		delegate.execute(stepExecution);
	}

}