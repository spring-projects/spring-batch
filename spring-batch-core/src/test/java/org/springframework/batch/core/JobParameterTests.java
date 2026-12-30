/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core;

import java.util.Date;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.parameters.JobParameter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
class JobParameterTests {

	@Test
	void testConstructorNameNotNull() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new JobParameter<>(null, "test", String.class, true));
		assertEquals("name must not be null", exception.getMessage());
	}

	@Test
	void testConstructorValueNotNull() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new JobParameter<>("param", null, String.class, true));
		assertEquals("value must not be null", exception.getMessage());
	}

	@Test
	void testConstructorTypeNotNull() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new JobParameter<>("param", "test", null, true));
		assertEquals("type must not be null", exception.getMessage());
	}

	@Test
	void testStringParameter() {
		JobParameter<String> jobParameter = new JobParameter<>("param", "test", String.class, true);
		assertEquals("param", jobParameter.name());
		assertEquals("test", jobParameter.value());
		assertEquals(String.class, jobParameter.type());
		assertTrue(jobParameter.identifying());
	}

	@Test
	void testLongParameter() {
		JobParameter<Long> jobParameter = new JobParameter<>("param", 1L, Long.class, true);
		assertEquals("param", jobParameter.name());
		assertEquals(1L, jobParameter.value());
		assertEquals(Long.class, jobParameter.type());
		assertTrue(jobParameter.identifying());
	}

	@Test
	void testDoubleParameter() {
		JobParameter<Double> jobParameter = new JobParameter<>("param", 1.1, Double.class, true);
		assertEquals("param", jobParameter.name());
		assertEquals(1.1, jobParameter.value());
		assertEquals(Double.class, jobParameter.type());
		assertTrue(jobParameter.identifying());
	}

	@Test
	void testDateParameter() {
		Date epoch = new Date(0L);
		JobParameter<Date> jobParameter = new JobParameter<>("param", epoch, Date.class, true);
		assertEquals("param", jobParameter.name());
		assertEquals(new Date(0L), jobParameter.value());
		assertEquals(Date.class, jobParameter.type());
		assertTrue(jobParameter.identifying());
	}

	// Job parameters are equal if their names are equal

	@Test
	void testEquals() {
		JobParameter<String> jobParameter = new JobParameter<>("param", "test1", String.class, true);
		JobParameter<String> testParameter = new JobParameter<>("param", "test2", String.class, true);
		assertEquals(jobParameter, testParameter);
	}

	@Test
	void testHashcode() {
		JobParameter<String> jobParameter = new JobParameter<>("param", "test1", String.class, true);
		JobParameter<String> testParameter = new JobParameter<>("param", "test2", String.class, true);
		assertEquals(testParameter.hashCode(), jobParameter.hashCode());
	}

}