/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.support;

import org.springframework.batch.core.scope.JobScope;
import org.springframework.batch.core.scope.StepScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@code Configuration} class that provides {@link StepScope} and {@link JobScope}.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
@Configuration(proxyBeanMethods = false)
public class ScopeConfiguration {

	private static final StepScope stepScope;

	private static final JobScope jobScope;

	static {
		jobScope = new JobScope();
		jobScope.setAutoProxy(false);

		stepScope = new StepScope();
		stepScope.setAutoProxy(false);
	}

	/**
	 * @return The instance of {@link StepScope}.
	 */
	@Bean
	public static StepScope stepScope() {
		return stepScope;
	}

	/**
	 * @return The instance of {@link JobScope}.
	 */
	@Bean
	public static JobScope jobScope() {
		return jobScope;
	}

}
