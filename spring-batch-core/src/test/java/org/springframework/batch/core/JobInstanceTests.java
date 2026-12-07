/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.JobInstance;
import org.springframework.util.SerializationUtils;

/**
 * @author dsyer
 *
 **/
class JobInstanceTests {

	private JobInstance instance = new JobInstance(11L, "job");

	@Test
	void testGetName() {
		instance = new JobInstance(1L, "foo");
		assertEquals("foo", instance.getJobName());
	}

	@Test
	void testGetJob() {
		assertEquals("job", instance.getJobName());
	}

	@Test
	void testSerialization() {
		instance = new JobInstance(1L, "jobName");
		assertEquals(instance, SerializationUtils.clone(instance));
	}

	@Test
	void testGetInstanceId() {
		assertEquals(11, instance.getInstanceId());
	}

}
