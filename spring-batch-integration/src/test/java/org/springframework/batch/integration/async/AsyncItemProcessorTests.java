/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.async;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.test.MetaDataInstanceFactory;
import org.springframework.batch.test.StepScopeTestUtils;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

class AsyncItemProcessorTests {

	private AsyncItemProcessor<String, String> processor;

	private ItemProcessor<String, String> delegate = item -> item + item;

	@Test
	void testExecution() throws Exception {
		processor = new AsyncItemProcessor<>(delegate);
		Future<String> result = processor.process("foo");
		assertEquals("foofoo", result.get());
	}

	@Test
	void testExecutionInStepScope() throws Exception {
		delegate = item -> {
			StepContext context = StepSynchronizationManager.getContext();
			assertTrue(context != null && context.getStepExecution() != null);
			return item + item;
		};
		processor = new AsyncItemProcessor<>(delegate);
		Future<String> result = StepScopeTestUtils.doInStepScope(MetaDataInstanceFactory.createStepExecution(),
				() -> processor.process("foo"));
		assertEquals("foofoo", result.get());
	}

	@Test
	void testMultiExecution() throws Exception {
		processor = new AsyncItemProcessor<>(delegate);
		processor.setTaskExecutor(new SimpleAsyncTaskExecutor());
		List<Future<String>> list = new ArrayList<>();
		for (int count = 0; count < 10; count++) {
			list.add(processor.process("foo" + count));
		}
		for (Future<String> future : list) {
			assertTrue(future.get().matches("foo.*foo.*"));
		}
	}

}
