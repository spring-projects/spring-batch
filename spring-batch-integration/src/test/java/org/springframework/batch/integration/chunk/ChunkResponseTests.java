/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.batch.test.MetaDataInstanceFactory;
import org.springframework.util.SerializationUtils;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class ChunkResponseTests {

	private final ChunkResponse response = new ChunkResponse(0, 111L,
			MetaDataInstanceFactory.createStepExecution().createStepContribution());

	@Test
	void testGetJobId() {
		assertEquals(Long.valueOf(111L), response.getJobInstanceId());
	}

	@Test
	void testGetStepContribution() {
		assertNotNull(response.getStepContribution());
	}

	@Test
	void testToString() {
		assertEquals(
				"ChunkResponse: jobId=111, sequence=0, stepContribution=[StepContribution: read=0, written=0, filtered=0, readSkips=0, writeSkips=0, processSkips=0, exitStatus=EXECUTING], successful=true",
				response.toString());
	}

	@Test
	void testSerializable() {
		ChunkResponse result = SerializationUtils.clone(response);
		assertNotNull(result.getStepContribution());
		assertEquals(Long.valueOf(111L), result.getJobInstanceId());
	}

}
