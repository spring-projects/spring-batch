/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.springframework.beans.NotReadablePropertyException;

/**
 * @author Dan Garrette
 * @since 2.0
 */
class BeanWrapperFieldExtractorTests {

	private final BeanWrapperFieldExtractor<Name> extractor = new BeanWrapperFieldExtractor<>();

	@Test
	void testExtract() {
		extractor.setNames(new String[] { "first", "last", "born" });

		String first = "Alan";
		String last = "Turing";
		int born = 1912;

		Name n = new Name(first, last, born);
		Object[] values = extractor.extract(n);

		assertEquals(3, values.length);
		assertEquals(first, values[0]);
		assertEquals(last, values[1]);
		assertEquals(born, values[2]);
	}

	@Test
	void testExtract_invalidProperty() {
		extractor.setNames(new String[] { "first", "last", "birthday" });

		String first = "Alan";
		String last = "Turing";
		int born = 1912;

		Name n = new Name(first, last, born);

		Exception exception = assertThrows(NotReadablePropertyException.class, () -> extractor.extract(n));
		assertTrue(exception.getMessage().startsWith("Invalid property 'birthday'"));
	}

	@Test
	void testNamesPropertyMustBeSet() {
		assertThrows(IllegalArgumentException.class, () -> extractor.setNames(null));
	}

}
