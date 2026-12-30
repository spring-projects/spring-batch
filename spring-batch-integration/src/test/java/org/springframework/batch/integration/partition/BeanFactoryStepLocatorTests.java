/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.partition;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobInterruptedException;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;

class BeanFactoryStepLocatorTests {

	private final BeanFactoryStepLocator stepLocator = new BeanFactoryStepLocator();

	private final DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();

	@Test
	void testGetStep() {
		beanFactory.registerSingleton("foo", new StubStep("foo"));
		stepLocator.setBeanFactory(beanFactory);
		assertNotNull(stepLocator.getStep("foo"));
	}

	private static final class StubStep implements Step {

		private final String name;

		public StubStep(String name) {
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
			return 0;
		}

	}

}
