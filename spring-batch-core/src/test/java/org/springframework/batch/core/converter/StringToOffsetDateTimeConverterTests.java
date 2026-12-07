/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test class for {@link StringToOffsetDateTimeConverter}.
 *
 * @author Eunbin Son
 */
class StringToOffsetDateTimeConverterTests {

	private final StringToOffsetDateTimeConverter converter = new StringToOffsetDateTimeConverter();

	@Test
	void testConvert() {
		// given
		String dateTime = "2023-12-25T10:30:00+09:00";

		// when
		OffsetDateTime converted = converter.convert(dateTime);

		// then
		OffsetDateTime expected = OffsetDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneOffset.of("+09:00"));
		assertEquals(expected, converted);
	}

	@Test
	void testConvertWithUTC() {
		// given
		String dateTime = "2023-12-25T10:30:00Z";

		// when
		OffsetDateTime converted = converter.convert(dateTime);

		// then
		OffsetDateTime expected = OffsetDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneOffset.UTC);
		assertEquals(expected, converted);
	}

}
