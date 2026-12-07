/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.policy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.policy.TimeoutTerminationPolicy;

class TimeoutCompletionPolicyTests {

	@Test
	void testSimpleTimeout() throws Exception {
		TimeoutTerminationPolicy policy = new TimeoutTerminationPolicy(20L);
		RepeatContext context = policy.start(null);
		assertFalse(policy.isComplete(context));
		Thread.sleep(50L);
		assertTrue(policy.isComplete(context));
	}

	@Test
	void testSuccessfulResult() {
		TimeoutTerminationPolicy policy = new TimeoutTerminationPolicy();
		RepeatContext context = policy.start(null);
		assertFalse(policy.isComplete(context, null));
	}

	@Test
	void testNonContinuableResult() {
		TimeoutTerminationPolicy policy = new TimeoutTerminationPolicy();
		RepeatStatus result = RepeatStatus.FINISHED;
		assertTrue(policy.isComplete(policy.start(null), result));
	}

	@Test
	void testUpdate() throws Exception {
		TimeoutTerminationPolicy policy = new TimeoutTerminationPolicy(20L);
		RepeatContext context = policy.start(null);
		assertFalse(policy.isComplete(context));
		Thread.sleep(50L);
		assertTrue(policy.isComplete(context));
		policy.update(context);
		// update doesn't change completeness
		assertTrue(policy.isComplete(context));
	}

}
