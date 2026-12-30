/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.springframework.batch.infrastructure.item.json.domain.Trade;

/**
 * @author Mahmoud Ben Hassine
 */
class GsonJsonFileItemWriterFunctionalTests extends JsonFileItemWriterFunctionalTests {

	@Override
	protected JsonObjectMarshaller<Trade> getJsonObjectMarshaller() {
		return new GsonJsonObjectMarshaller<>();
	}

	@Override
	protected JsonObjectMarshaller<Trade> getJsonObjectMarshallerWithPrettyPrint() {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		return new GsonJsonObjectMarshaller<>(gson);
	}

	@Override
	protected String getExpectedPrettyPrintedFile() {
		return "expected-trades-gson-pretty-print.json";
	}

	@Override
	protected String getMarshallerName() {
		return "gson";
	}

}
