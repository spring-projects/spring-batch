/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.integration.partition;

import java.io.IOException;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Mahmoud Ben Hassine
 */
class StepExecutionRequestTests {

	private static final String SERIALIZED_REQUEST = """
			{"stepName":"step","stepExecutionId":1}""";

	private final JsonMapper jsonMapper = new JsonMapper();

	@Test
	void stepExecutionRequestShouldBeSerializableWithJackson() throws IOException {
		// given
		StepExecutionRequest request = new StepExecutionRequest("step", 1L);

		// when
		String serializedRequest = this.jsonMapper.writeValueAsString(request);

		// then
		assertEquals(SERIALIZED_REQUEST, serializedRequest);
	}

	@Test
	void stepExecutionRequestShouldBeDeserializableWithJackson() throws IOException {
		// when
		StepExecutionRequest deserializedRequest = this.jsonMapper.readValue(SERIALIZED_REQUEST,
				StepExecutionRequest.class);

		// then
		assertNotNull(deserializedRequest);
		assertEquals("step", deserializedRequest.getStepName());
		assertEquals(1L, deserializedRequest.getStepExecutionId().longValue());
	}

}
