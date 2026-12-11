/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.util.StringUtils;

@SpringJUnitConfig
class StepScopeDestructionCallbackIntegrationTests {

	@Autowired
	@Qualifier("proxied")
	private Step proxied;

	@Autowired
	@Qualifier("nested")
	private Step nested;

	@Autowired
	@Qualifier("ref")
	private Step ref;

	@Autowired
	@Qualifier("foo")
	private Collaborator foo;

	@BeforeEach
	@AfterEach
	void resetMessage() {
		TestDisposableCollaborator.message = "none";
		TestAdvice.names.clear();
	}

	@Test
	void testDisposableScopedProxy() throws Exception {
		assertNotNull(proxied);
		JobInstance jobInstance = new JobInstance(0L, "job");
		JobExecution jobExecution = new JobExecution(0L, jobInstance, JobParameters.EMPTY);
		StepExecution step = new StepExecution(1L, "step", jobExecution);
		proxied.execute(step);
		assertEquals(1, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "destroyed"));
	}

	@Test
	void testDisposableInnerScopedProxy() throws Exception {
		assertNotNull(nested);
		JobInstance jobInstance = new JobInstance(0L, "job");
		JobExecution jobExecution = new JobExecution(0L, jobInstance, JobParameters.EMPTY);
		StepExecution step = new StepExecution(1L, "step", jobExecution);
		nested.execute(step);
		assertEquals(1, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "destroyed"));
	}

	@Test
	void testProxiedScopedProxy() throws Exception {
		assertNotNull(nested);
		JobInstance jobInstance = new JobInstance(0L, "job");
		JobExecution jobExecution = new JobExecution(0L, jobInstance, JobParameters.EMPTY);
		StepExecution step = new StepExecution(1L, "step", jobExecution);
		nested.execute(step);
		assertEquals(4, TestAdvice.names.size());
		assertEquals("bar", TestAdvice.names.get(0));
		assertEquals(1, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "destroyed"));
	}

	@Test
	void testRefScopedProxy() throws Exception {
		assertNotNull(ref);
		JobInstance jobInstance = new JobInstance(0L, "job");
		JobExecution jobExecution = new JobExecution(0L, jobInstance, JobParameters.EMPTY);
		StepExecution step = new StepExecution(1L, "step", jobExecution);
		ref.execute(step);
		assertEquals(4, TestAdvice.names.size());
		assertEquals("spam", TestAdvice.names.get(0));
		assertEquals(2, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "destroyed"));
		assertEquals(1, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "bar:destroyed"));
		assertEquals(1, StringUtils.countOccurrencesOf(TestDisposableCollaborator.message, "spam:destroyed"));
	}

	@Test
	void testProxiedNormalBean() {
		assertNotNull(nested);
		String name = foo.getName();
		assertEquals(1, TestAdvice.names.size());
		assertEquals(name, TestAdvice.names.get(0));
	}

}
