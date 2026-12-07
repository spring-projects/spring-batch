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
 * Test class for {@link OffsetDateTimeToStringConverter}.
 *
 * @author Eunbin Son
 */
class OffsetDateTimeToStringConverterTests {

	private final OffsetDateTimeToStringConverter converter = new OffsetDateTimeToStringConverter();

	@Test
	void testConvert() {
		// given
		OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneOffset.of("+09:00"));

		// when
		String converted = converter.convert(offsetDateTime);

		// then
		assertEquals("2023-12-25T10:30:00+09:00", converted);
	}

	@Test
	void testConvertWithUTC() {
		// given
		OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 12, 25, 10, 30, 0, 0, ZoneOffset.UTC);

		// when
		String converted = converter.convert(offsetDateTime);

		// then
		assertEquals("2023-12-25T10:30:00Z", converted);
	}

}
