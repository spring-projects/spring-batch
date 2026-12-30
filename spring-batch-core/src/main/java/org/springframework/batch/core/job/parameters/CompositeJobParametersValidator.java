/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.parameters;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

/**
 * Composite {@link JobParametersValidator} that passes the job parameters through a
 * sequence of injected <code>JobParametersValidator</code>s
 *
 * @author Morten Andersen-Gott
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeJobParametersValidator implements JobParametersValidator, InitializingBean {

	private List<JobParametersValidator> validators;

	/**
	 * Validates the JobParameters according to the injected JobParameterValidators
	 * Validation stops and exception is thrown on first validation error
	 * @param parameters some {@link JobParameters}
	 * @throws InvalidJobParametersException if the parameters are invalid
	 */
	@Override
	public void validate(@Nullable JobParameters parameters) throws InvalidJobParametersException {
		for (JobParametersValidator validator : validators) {
			validator.validate(parameters);
		}
	}

	/**
	 * Public setter for the validators
	 * @param validators list of validators to be used by the
	 * CompositeJobParametersValidator.
	 */
	public void setValidators(List<JobParametersValidator> validators) {
		this.validators = validators;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.state(validators != null, "The 'validators' may not be null");
		Assert.state(!validators.isEmpty(), "The 'validators' may not be empty");
	}

}
