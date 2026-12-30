/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import com.google.gson.JsonSyntaxException;

import org.springframework.batch.infrastructure.item.json.domain.Trade;

/**
 * @author Mahmoud Ben Hassine
 */
class GsonJsonItemReaderFunctionalTests extends JsonItemReaderFunctionalTests {

	@Override
	protected JsonObjectReader<Trade> getJsonObjectReader() {
		return new GsonJsonObjectReader<>(Trade.class);
	}

	@Override
	protected Class<? extends Exception> getJsonParsingException() {
		return JsonSyntaxException.class;
	}

}
