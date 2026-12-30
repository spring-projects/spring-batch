/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.scope.context.StepContext;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.item.ChunkProcessor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.test.MetaDataInstanceFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ChunkTaskExecutorItemWriterTests {

	@Test
	void stepContextIsPropagatedToWorkerThread() throws Exception {
		// given
		StepExecution stepExecution = MetaDataInstanceFactory.createStepExecution();
		AtomicReference<StepContext> capturedContext = new AtomicReference<>();
		ChunkProcessor<String> chunkProcessor = (chunk, contribution) -> {
			capturedContext.set(StepSynchronizationManager.getContext());
			contribution.setExitStatus(ExitStatus.COMPLETED);
		};
		ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
		taskExecutor.setCorePoolSize(1);
		taskExecutor.setThreadNamePrefix("worker-thread-");
		taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
		taskExecutor.afterPropertiesSet();
		try {
			ChunkTaskExecutorItemWriter<String> itemWriter = new ChunkTaskExecutorItemWriter<>(chunkProcessor,
					taskExecutor);
			itemWriter.beforeStep(stepExecution);

			// when
			itemWriter.write(Chunk.of("foo", "bar"));
			ExitStatus exitStatus = itemWriter.afterStep(stepExecution);

			// then
			assertEquals(ExitStatus.COMPLETED.getExitCode(), exitStatus.getExitCode());
			StepContext context = capturedContext.get();
			assertNotNull(context, "StepContext should be available on the worker thread");
			assertEquals(stepExecution, context.getStepExecution());
		}
		finally {
			taskExecutor.shutdown();
		}
	}

}
