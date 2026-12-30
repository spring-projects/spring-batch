/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.test.MetaDataInstanceFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkProcessorChunkRequestHandlerTests {

	private final ChunkProcessorChunkRequestHandler<Object> handler = new ChunkProcessorChunkRequestHandler<>();

	protected int count = 0;

	@Test
	void testVanillaHandleChunk() throws Exception {
		// given
		handler.setChunkProcessor((chunk, contribution) -> count += chunk.size());
		StepContribution stepContribution = MetaDataInstanceFactory.createStepExecution().createStepContribution();
		Chunk items = Chunk.of("foo", "bar");
		ChunkRequest chunkRequest = new ChunkRequest<>(0, items, 12L, stepContribution);

		// when
		ChunkResponse response = handler.handle(chunkRequest);

		// then
		assertEquals(stepContribution, response.getStepContribution());
		assertEquals(12, response.getJobInstanceId().longValue());
		assertTrue(response.isSuccessful());
		assertEquals(2, count);
	}

}
