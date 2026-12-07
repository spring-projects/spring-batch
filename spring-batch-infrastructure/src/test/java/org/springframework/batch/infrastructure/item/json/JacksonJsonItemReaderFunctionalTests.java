/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import tools.jackson.core.JacksonException;

import org.springframework.batch.infrastructure.item.json.domain.Trade;

/**
 * @author Mahmoud Ben Hassine
 */
class JacksonJsonItemReaderFunctionalTests extends JsonItemReaderFunctionalTests {

	@Override
	protected JsonObjectReader<Trade> getJsonObjectReader() {
		return new JacksonJsonObjectReader<>(Trade.class);
	}

	@Override
	protected Class<? extends Exception> getJsonParsingException() {
		return JacksonException.class;
	}

}
