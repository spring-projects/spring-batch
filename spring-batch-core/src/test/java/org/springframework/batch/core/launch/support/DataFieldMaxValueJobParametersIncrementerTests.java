/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.launch.support;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.parameters.DataFieldMaxValueJobParametersIncrementer;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Mahmoud Ben Hassine
 */
class DataFieldMaxValueJobParametersIncrementerTests {

	private final DataFieldMaxValueIncrementer incrementer = mock();

	@Test
	void testInvalidKey() {
		DataFieldMaxValueJobParametersIncrementer jobParametersIncrementer = new DataFieldMaxValueJobParametersIncrementer(
				this.incrementer);
		Exception exception = assertThrows(IllegalArgumentException.class, () -> jobParametersIncrementer.setKey(""));
		assertEquals("key must not be null or empty", exception.getMessage());
	}

	@Test
	void testInvalidDataFieldMaxValueIncrementer() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new DataFieldMaxValueJobParametersIncrementer(null));
		assertEquals("dataFieldMaxValueIncrementer must not be null", exception.getMessage());
	}

	@Test
	void testGetNext() {
		// given
		JobParameters jobParameters = new JobParameters();
		when(this.incrementer.nextLongValue()).thenReturn(10L);
		DataFieldMaxValueJobParametersIncrementer jobParametersIncrementer = new DataFieldMaxValueJobParametersIncrementer(
				this.incrementer);

		// when
		JobParameters nextParameters = jobParametersIncrementer.getNext(jobParameters);

		// then
		Long runId = nextParameters.getLong("run.id");
		assertEquals(Long.valueOf(10L), runId);
	}

	@Test
	void testGetNextAppend() {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addString("foo", "bar").toJobParameters();
		when(this.incrementer.nextLongValue()).thenReturn(10L);
		DataFieldMaxValueJobParametersIncrementer jobParametersIncrementer = new DataFieldMaxValueJobParametersIncrementer(
				this.incrementer);

		// when
		JobParameters nextParameters = jobParametersIncrementer.getNext(jobParameters);

		// then
		Long runId = nextParameters.getLong("run.id");
		String foo = nextParameters.getString("foo");
		assertEquals(Long.valueOf(10L), runId);
		assertEquals("bar", foo);
	}

	@Test
	void testGetNextOverride() {
		// given
		JobParameters jobParameters = new JobParametersBuilder().addLong("run.id", 1L).toJobParameters();
		when(this.incrementer.nextLongValue()).thenReturn(10L);
		DataFieldMaxValueJobParametersIncrementer jobParametersIncrementer = new DataFieldMaxValueJobParametersIncrementer(
				this.incrementer);

		// when
		JobParameters nextParameters = jobParametersIncrementer.getNext(jobParameters);

		// then
		Long runId = nextParameters.getLong("run.id");
		assertEquals(Long.valueOf(10L), runId);
	}

}