/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.dao.jdbc;

import org.jspecify.annotations.NonNull;

import org.springframework.batch.core.job.JobKeyGenerator;
import org.springframework.batch.core.job.parameters.JobParameters;

public class CustomJobKeyGenerator implements JobKeyGenerator {

	@Override
	public @NonNull String generateKey(@NonNull JobParameters source) {
		return "1";
	}

}