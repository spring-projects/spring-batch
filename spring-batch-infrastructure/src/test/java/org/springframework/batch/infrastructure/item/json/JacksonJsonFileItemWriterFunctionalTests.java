/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.batch.infrastructure.item.json.domain.Trade;

/**
 * @author Mahmoud Ben Hassine
 */
class JacksonJsonFileItemWriterFunctionalTests extends JsonFileItemWriterFunctionalTests {

	@Override
	protected JsonObjectMarshaller<Trade> getJsonObjectMarshaller() {
		return new JacksonJsonObjectMarshaller<>();
	}

	@Override
	protected JsonObjectMarshaller<Trade> getJsonObjectMarshallerWithPrettyPrint() {
		return new JacksonJsonObjectMarshaller<>(new JsonMapper());
	}

	@Override
	protected String getExpectedPrettyPrintedFile() {
		return "expected-trades-jackson-pretty-print.json";
	}

	@Override
	protected String getMarshallerName() {
		return "jackson";
	}

}
