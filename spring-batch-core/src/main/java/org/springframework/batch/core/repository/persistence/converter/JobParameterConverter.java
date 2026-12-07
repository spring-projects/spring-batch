/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.persistence.converter;

import org.springframework.batch.core.repository.persistence.JobParameter;
import org.springframework.util.ClassUtils;

/**
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 * @since 5.2.0
 */
public class JobParameterConverter {

	@SuppressWarnings("unchecked")
	public <T> org.springframework.batch.core.job.parameters.JobParameter<T> toJobParameter(JobParameter<T> source) {
		try {
			return new org.springframework.batch.core.job.parameters.JobParameter<>(source.name(), source.value(),
					(Class<T>) ClassUtils.forName(source.type(), null), source.identifying());
		}
		catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	public <T> JobParameter<T> fromJobParameter(org.springframework.batch.core.job.parameters.JobParameter<T> source) {
		return new JobParameter<>(source.name(), source.value(), source.type().getName(), source.identifying());
	}

}
