/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobInterruptedException;
import org.springframework.batch.core.job.SimpleJob;

/**
 * Tests for StepLocatorStepFactoryBean.
 *
 * @author tvaughan
 */
class StepLocatorStepFactoryBeanTests {

	@Test
	void testFoo() throws Exception {
		Step testStep1 = buildTestStep("foo");
		Step testStep2 = buildTestStep("bar");
		Step testStep3 = buildTestStep("baz");

		SimpleJob simpleJob = new SimpleJob(); // is a StepLocator
		simpleJob.addStep(testStep1);
		simpleJob.addStep(testStep2);
		simpleJob.addStep(testStep3);

		StepLocatorStepFactoryBean stepLocatorStepFactoryBean = new StepLocatorStepFactoryBean();
		stepLocatorStepFactoryBean.setStepLocator(simpleJob);
		stepLocatorStepFactoryBean.setStepName("bar");
		assertEquals(testStep2, stepLocatorStepFactoryBean.getObject());
	}

	private Step buildTestStep(String stepName) {
		return new Step() {
			@Override
			public String getName() {
				return stepName;
			}

			@Override
			public boolean isAllowStartIfComplete() {
				throw new UnsupportedOperationException("Not supported yet.");
			}

			@Override
			public int getStartLimit() {
				throw new UnsupportedOperationException("Not supported yet.");
			}

			@Override
			public void execute(StepExecution stepExecution) throws JobInterruptedException {
				throw new UnsupportedOperationException("Not supported yet.");
			}
		};
	}

	@Test
	void testGetObjectType() {
		assertTrue(new StepLocatorStepFactoryBean().getObjectType().isAssignableFrom(Step.class));
	}

}
