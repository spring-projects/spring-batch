/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link StringToDateConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class StringToDateConverterTests {

	private final StringToDateConverter converter = new StringToDateConverter();

	@Test
	void convert() {
		// given
		String date = "1970-01-01T00:00:00Z";

		// when
		Date converted = this.converter.convert(date);

		// then
		Assertions.assertEquals(Date.from(Instant.EPOCH), converted);
	}

}