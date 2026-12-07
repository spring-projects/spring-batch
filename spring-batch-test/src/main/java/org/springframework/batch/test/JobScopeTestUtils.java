/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test;

import java.util.concurrent.Callable;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.scope.JobScope;
import org.springframework.batch.core.scope.context.JobSynchronizationManager;

/**
 * Utility class for creating and manipulating {@link JobScope} in unit tests. This is
 * useful when you want to use the Spring test support and inject dependencies into your
 * test case that happen to be job scoped in the application context.
 *
 * @author Dave Syer
 * @author Jimmy Praet
 * @author Mahmoud Ben Hassine
 * @author Taeik Lim
 */
public abstract class JobScopeTestUtils {

	private JobScopeTestUtils() {
	}

	public static <T> T doInJobScope(JobExecution jobExecution, Callable<T> callable) throws Exception {
		try {
			JobSynchronizationManager.register(jobExecution);
			return callable.call();
		}
		finally {
			JobSynchronizationManager.release();
		}
	}

}
