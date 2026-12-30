/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobSupport;

/**
 * @author Dave Syer
 *
 */
class GroupAwareJobTests {

	private final Job job = new JobSupport("foo");

	@Test
	void testCreateJob() {
		GroupAwareJob result = new GroupAwareJob("group", job);
		assertEquals("group.foo", result.getName());
	}

	@Test
	void testGetJobName() {
		GroupAwareJob result = new GroupAwareJob("jobs", job);
		assertEquals("jobs.foo", result.getName());
	}

	@Test
	void testToString() {
		GroupAwareJob result = new GroupAwareJob("jobs", job);
		assertEquals("JobSupport: [name=jobs.foo]", result.toString());
	}

}
