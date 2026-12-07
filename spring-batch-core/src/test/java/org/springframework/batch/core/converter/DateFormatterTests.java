/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Stefano Cordio
 */
class DateFormatterTests {

	private final DateFormatter underTest = new DateFormatter();

	@Test
	void testParse() {
		// given
		String date = "1970-01-01T00:00:00Z";

		// when
		Date converted = underTest.parse(date, Locale.getDefault());

		// then
		assertEquals(Date.from(Instant.EPOCH), converted);
	}

	@Test
	void testPrint() {
		// given
		Date date = Date.from(Instant.EPOCH);

		// when
		String converted = underTest.print(date, Locale.getDefault());

		// then
		assertEquals("1970-01-01T00:00:00Z", converted);
	}

}
