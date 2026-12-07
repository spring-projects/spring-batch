/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test;

import java.util.concurrent.Callable;

import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.scope.StepScope;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;

/**
 * Utility class for creating and manipulating {@link StepScope} in unit tests. This is
 * useful when you want to use the Spring test support and inject dependencies into your
 * test case that happen to be step scoped in the application context.
 *
 * @author Dave Syer
 * @author Taeik Lim
 *
 */
public abstract class StepScopeTestUtils {

	private StepScopeTestUtils() {
	}

	public static <T> T doInStepScope(StepExecution stepExecution, Callable<T> callable) throws Exception {
		try {
			StepSynchronizationManager.register(stepExecution);
			return callable.call();
		}
		finally {
			StepSynchronizationManager.close();
		}
	}

}
