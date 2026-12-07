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
 * Test class for {@link ZonedDateTimeToStringConverter}.
 *
 * @author Eunbin Son
 */
class ZonedDateTimeToStringConverterTests {

	private final ZonedDateTimeToStringConverter converter = new ZonedDateTimeToStringConverter();

	@Test
	void testConvert() {
		// given
		ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneId.of("Asia/Seoul"));

		// when
		String converted = converter.convert(zonedDateTime);

		// then
		assertEquals("2023-12-25T10:30:00+09:00[Asia/Seoul]", converted);
	}

	@Test
	void testConvertWithUTC() {
		// given
		ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneId.of("UTC"));

		// when
		String converted = converter.convert(zonedDateTime);

		// then
		assertEquals("2023-12-25T10:30:00Z[UTC]", converted);
	}

}
