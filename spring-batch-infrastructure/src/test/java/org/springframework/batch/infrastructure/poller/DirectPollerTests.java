/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.poller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.poller.DirectPoller;
import org.springframework.batch.infrastructure.poller.Poller;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class DirectPollerTests {

	private final Set<String> repository = new HashSet<>();

	@Test
	void testSimpleSingleThreaded() throws Exception {

		Callable<String> callback = () -> {
			Set<String> executions = new HashSet<>(repository);
			if (executions.isEmpty()) {
				return null;
			}
			return executions.iterator().next();
		};

		sleepAndCreateStringInBackground(500L);

		Future<String> task = new DirectPoller<String>(100L).poll(callback);

		String value = task.get(1000L, TimeUnit.MILLISECONDS);
		assertEquals("foo", value);

	}

	@Test
	void testTimeUnit() throws Exception {

		Callable<String> callback = () -> {
			Set<String> executions = new HashSet<>(repository);
			if (executions.isEmpty()) {
				return null;
			}
			return executions.iterator().next();
		};

		sleepAndCreateStringInBackground(500L);

		Future<String> task = new DirectPoller<String>(100L).poll(callback);

		String value = task.get(1L, TimeUnit.SECONDS);
		assertEquals("foo", value);

	}

	@Test
	void testWithError() {

		Callable<String> callback = () -> {
			Set<String> executions = new HashSet<>(repository);
			if (executions.isEmpty()) {
				return null;
			}
			throw new RuntimeException("Expected");
		};

		Poller<String> poller = new DirectPoller<>(100L);

		sleepAndCreateStringInBackground(500L);

		Exception exception = assertThrows(ExecutionException.class,
				() -> poller.poll(callback).get(1000L, TimeUnit.MILLISECONDS));
		assertEquals("Expected", exception.getCause().getMessage());
	}

	private void sleepAndCreateStringInBackground(long duration) {
		new Thread(() -> {
			try {
				Thread.sleep(duration);
				repository.add("foo");
			}
			catch (Exception e) {
				throw new IllegalStateException("Unexpected");
			}
		}).start();
	}

}
