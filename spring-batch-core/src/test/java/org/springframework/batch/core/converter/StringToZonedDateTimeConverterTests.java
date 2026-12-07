/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.converter;

import java.time.ZonedDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test class for {@link StringToZonedDateTimeConverter}.
 *
 * @author Eunbin Son
 */
class StringToZonedDateTimeConverterTests {

	private final StringToZonedDateTimeConverter converter = new StringToZonedDateTimeConverter();

	@Test
	void testConvert() {
		// given
		String dateTime = "2023-12-25T10:30:00+09:00[Asia/Seoul]";

		// when
		ZonedDateTime converted = converter.convert(dateTime);

		// then
		ZonedDateTime expected = ZonedDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneId.of("Asia/Seoul"));
		assertEquals(expected, converted);
	}

	@Test
	void testConvertWithUTC() {
		// given
		String dateTime = "2023-12-25T10:30:00Z[UTC]";

		// when
		ZonedDateTime converted = converter.convert(dateTime);

		// then
		ZonedDateTime expected = ZonedDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneId.of("UTC"));
		assertEquals(expected, converted);
	}

}
