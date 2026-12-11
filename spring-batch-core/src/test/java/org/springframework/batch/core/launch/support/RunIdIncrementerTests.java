/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;

/**
 * @author Dave Syer
 * @author Michael Minella
 * @author Mahmoud Ben Hassine
 *
 */
class RunIdIncrementerTests {

	private final RunIdIncrementer incrementer = new RunIdIncrementer();

	@Test
	void testGetNext() {
		JobParameters next = incrementer.getNext(JobParameters.EMPTY);
		assertEquals(1, next.getLong("run.id"));
		JobParameters nextNext = incrementer.getNext(next);
		assertEquals(2, nextNext.getLong("run.id"));
	}

	@Test
	void testGetNextAppends() {
		JobParameters jobParameters = new JobParametersBuilder().addString("foo", "bar").toJobParameters();
		JobParameters next = incrementer.getNext(jobParameters);
		assertEquals(1, next.getLong("run.id"));
		assertEquals("bar", next.getString("foo"));
	}

	@Test
	void testGetNextNamed() {
		incrementer.setKey("foo");
		JobParameters next = incrementer.getNext(JobParameters.EMPTY);
		assertEquals(1, next.getLong("foo"));
	}

	@Test
	void testGetNextWhenRunIdIsString() {
		// given
		JobParameters parameters = new JobParametersBuilder().addString("run.id", "5").toJobParameters();

		// when
		JobParameters next = this.incrementer.getNext(parameters);

		// then
		assertEquals(Long.valueOf(6), next.getLong("run.id"));
	}

	@Test
	void testGetNextWhenRunIdIsInvalidString() {
		JobParameters jobParameters = new JobParametersBuilder().addString("run.id", "foo").toJobParameters();
		assertThrows(IllegalArgumentException.class, () -> this.incrementer.getNext(jobParameters));
	}

}
