/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.test.MetaDataInstanceFactory;
import org.springframework.util.SerializationUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class ChunkRequestTests {

	private final ChunkRequest<String> request = new ChunkRequest<>(0, Chunk.of("foo", "bar"), 111L,
			MetaDataInstanceFactory.createStepExecution().createStepContribution());

	@Test
	void testGetJobId() {
		assertEquals(111L, request.getJobInstanceId());
	}

	@Test
	void testGetItems() {
		assertEquals(2, request.getItems().size());
	}

	@Test
	void testGetStepContribution() {
		assertNotNull(request.getStepContribution());
	}

	@Test
	void testToString() {
		assertEquals(
				"ChunkRequest: jobId=111, sequence=0, contribution=[StepContribution: read=0, written=0, filtered=0, readSkips=0, writeSkips=0, processSkips=0, exitStatus=EXECUTING], item count=2",
				request.toString());
	}

	@Test
	void testSerializable() {
		ChunkRequest<String> result = SerializationUtils.clone(request);
		assertNotNull(result.getStepContribution());
		assertEquals(111L, result.getJobInstanceId());
		assertEquals(2, result.getItems().size());
	}

}
