/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * @author Dave Syer
 *
 */
class StepContextRepeatCallbackTests {

	private final StepExecution stepExecution = new StepExecution(123L, "foo",
			new JobExecution(0L, new JobInstance(1L, "job"), JobParameters.EMPTY));

	private boolean addedAttribute = false;

	private boolean removedAttribute = false;

	@AfterEach
	void cleanUpStepContext() {
		StepSynchronizationManager.close();
	}

	@Test
	void testDoInIteration() throws Exception {
		StepContextRepeatCallback callback = new StepContextRepeatCallback(stepExecution) {
			@Override
			public RepeatStatus doInChunkContext(RepeatContext context, ChunkContext chunkContext) throws Exception {
				assertEquals(Long.valueOf(123), chunkContext.getStepContext().getStepExecution().getId());
				return RepeatStatus.FINISHED;
			}
		};
		assertEquals(RepeatStatus.FINISHED, callback.doInIteration(null));
		assertEquals(ExitStatus.EXECUTING, stepExecution.getExitStatus());
	}

	@Test
	void testAddingAttributes() throws Exception {
		StepSynchronizationManager.register(stepExecution);
		StepContextRepeatCallback callback = new StepContextRepeatCallback(stepExecution) {
			@Override
			public RepeatStatus doInChunkContext(RepeatContext context, ChunkContext chunkContext) throws Exception {
				if (addedAttribute) {
					removedAttribute = chunkContext.hasAttribute("foo");
					chunkContext.removeAttribute("foo");
				}
				else {
					addedAttribute = true;
					chunkContext.setAttribute("foo", "bar");
				}
				return RepeatStatus.FINISHED;
			}
		};
		assertEquals(RepeatStatus.FINISHED, callback.doInIteration(null));
		assertTrue(addedAttribute);
		callback.doInIteration(null);
		assertTrue(removedAttribute);
		callback.doInIteration(null);
		assertFalse(removedAttribute);
	}

}
