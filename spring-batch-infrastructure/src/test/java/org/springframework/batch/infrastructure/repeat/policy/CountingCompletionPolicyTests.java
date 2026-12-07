/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.policy;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.context.RepeatContextSupport;
import org.springframework.batch.infrastructure.repeat.policy.CountingCompletionPolicy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountingCompletionPolicyTests {

	@Test
	void testDefaultBehaviour() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			@Override
			protected int getCount(RepeatContext context) {
				return 1;
			}
		};
		RepeatContext context = policy.start(null);
		assertTrue(policy.isComplete(context));
	}

	@Test
	void testNullResult() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			@Override
			protected int getCount(RepeatContext context) {
				return 1;
			}
		};
		policy.setMaxCount(10);
		RepeatContext context = policy.start(null);
		assertTrue(policy.isComplete(context, null));
	}

	@Test
	void testFinishedResult() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			@Override
			protected int getCount(RepeatContext context) {
				return 1;
			}
		};
		policy.setMaxCount(10);
		RepeatContext context = policy.start(null);
		assertTrue(policy.isComplete(context, RepeatStatus.FINISHED));
	}

	@Test
	void testDefaultBehaviourWithUpdate() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			int count = 0;

			@Override
			protected int getCount(RepeatContext context) {
				return count;
			}

			@Override
			protected int doUpdate(RepeatContext context) {
				count++;
				return 1;
			}
		};
		policy.setMaxCount(2);
		RepeatContext context = policy.start(null);
		policy.update(context);
		assertFalse(policy.isComplete(context));
		policy.update(context);
		assertTrue(policy.isComplete(context));
	}

	@Test
	void testUpdateNotSavedAcrossSession() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			int count = 0;

			@Override
			protected int getCount(RepeatContext context) {
				return count;
			}

			@Override
			protected int doUpdate(RepeatContext context) {
				super.doUpdate(context);
				count++;
				return 1;
			}

			@Override
			public RepeatContext start(RepeatContext context) {
				count = 0;
				return super.start(context);
			}
		};
		policy.setMaxCount(2);
		RepeatContextSupport session = new RepeatContextSupport(null);
		RepeatContext context = policy.start(session);
		policy.update(context);
		assertFalse(policy.isComplete(context));
		context = policy.start(session);
		policy.update(context);
		assertFalse(policy.isComplete(context));
	}

	@Test
	void testUpdateSavedAcrossSession() {
		CountingCompletionPolicy policy = new CountingCompletionPolicy() {
			int count = 0;

			@Override
			protected int getCount(RepeatContext context) {
				return count;
			}

			@Override
			protected int doUpdate(RepeatContext context) {
				super.doUpdate(context);
				count++;
				return 1;
			}

			@Override
			public RepeatContext start(RepeatContext context) {
				count = 0;
				return super.start(context);
			}
		};
		policy.setMaxCount(2);
		policy.setUseParent(true);
		RepeatContextSupport session = new RepeatContextSupport(null);
		RepeatContext context = policy.start(session);
		policy.update(context);
		assertFalse(policy.isComplete(context));
		context = policy.start(session);
		policy.update(context);
		assertTrue(policy.isComplete(context));
	}

}
