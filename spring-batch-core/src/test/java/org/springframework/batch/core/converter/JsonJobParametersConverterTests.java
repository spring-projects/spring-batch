/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.parameters.JobParameter;

/**
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 */
class JsonJobParametersConverterTests {

	@Test
	void testEncode() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		JobParameter<String> jobParameter = new JobParameter<>("name", "foo", String.class, false);

		// when
		String encodedJobParameter = converter.encode(jobParameter);

		// then
		Assertions.assertEquals(
				"{\"name\":\"name\",\"value\":\"foo\",\"type\":\"java.lang.String\",\"identifying\":false}",
				encodedJobParameter);
	}

	@Test
	void testEncodeWithDefaultIdentifyingFlag() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		JobParameter<String> jobParameter = new JobParameter<>("name", "foo", String.class);

		// when
		String encodedJobParameter = converter.encode(jobParameter);

		// then
		Assertions.assertEquals(
				"{\"name\":\"name\",\"value\":\"foo\",\"type\":\"java.lang.String\",\"identifying\":true}",
				encodedJobParameter);
	}

	@Test
	void testDecode() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		String encodedJobParameter = "{\"name\":\"name\",\"value\":\"foo\",\"type\":\"java.lang.String\",\"identifying\":\"false\"}";

		// when
		JobParameter<String> jobParameter = converter.decode("name", encodedJobParameter);

		// then
		Assertions.assertNotNull(jobParameter);
		Assertions.assertEquals("foo", jobParameter.value());
		Assertions.assertEquals(String.class, jobParameter.type());
		Assertions.assertFalse(jobParameter.identifying());
	}

	@Test
	void testDecodePrimitiveType() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		String encodedJobParameter = "{\"name\":\"year\",\"value\":\"1984\",\"type\":\"long\"}";

		// when
		JobParameter<Long> jobParameter = converter.decode("year", encodedJobParameter);

		// then
		Assertions.assertNotNull(jobParameter);
		Assertions.assertEquals(long.class, jobParameter.type());
		Assertions.assertEquals(1984L, jobParameter.value());
	}

	@Test
	void testDecodeWithBooleanIdentifyingFlag() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		String encodedJobParameter = "{\"name\":\"name\",\"value\":\"foo\",\"type\":\"java.lang.String\",\"identifying\":true}";

		// when
		JobParameter<String> jobParameter = converter.decode("name", encodedJobParameter);

		// then
		Assertions.assertNotNull(jobParameter);
		Assertions.assertEquals("foo", jobParameter.value());
		Assertions.assertEquals(String.class, jobParameter.type());
		Assertions.assertTrue(jobParameter.identifying());
	}

	@Test
	void testDecodeWithDefaultIdentifyingFlag() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		String encodedJobParameter = "{\"name\":\"name\",\"value\":\"foo\",\"type\":\"java.lang.String\"}";

		// when
		JobParameter<String> jobParameter = converter.decode("name", encodedJobParameter);

		// then
		Assertions.assertNotNull(jobParameter);
		Assertions.assertEquals("foo", jobParameter.value());
		Assertions.assertEquals(String.class, jobParameter.type());
		Assertions.assertTrue(jobParameter.identifying());
	}

	@Test
	void testDecodeWithDefaultIdentifyingFlagAndDefaultType() {
		// given
		JsonJobParametersConverter converter = new JsonJobParametersConverter();
		String encodedJobParameter = "{\"name\":\"name\",\"value\":\"foo\"}";

		// when
		JobParameter<String> jobParameter = converter.decode("name", encodedJobParameter);

		// then
		Assertions.assertNotNull(jobParameter);
		Assertions.assertEquals("name", jobParameter.name());
		Assertions.assertEquals("foo", jobParameter.value());
		Assertions.assertEquals(String.class, jobParameter.type());
		Assertions.assertTrue(jobParameter.identifying());
	}

}