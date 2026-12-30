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
 * Test class for {@link DateToStringConverter}.
 *
 * @author Mahmoud Ben Hassine
 */
class DateToStringConverterTests {

	private final DateToStringConverter converter = new DateToStringConverter();

	@Test
	void testConvert() {
		// given
		Date date = Date.from(Instant.EPOCH);

		// when
		String converted = this.converter.convert(date);

		// then
		Assertions.assertEquals("1970-01-01T00:00:00Z", converted);
	}

}