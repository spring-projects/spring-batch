/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.function.SupplierItemReader;

/**
 * Test class for {@link SupplierItemReader}.
 *
 * @author Mahmoud Ben Hassine
 */
class SupplierItemReaderTests {

	private final Supplier<String> supplier = new Supplier<>() {
		private int count = 1;

		@Override
		public @Nullable String get() {
			return count <= 2 ? "foo" + count++ : null;
		}
	};

	@Test
	void testMandatorySupplier() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new SupplierItemReader<String>(null),
				"A supplier is required");
	}

	@Test
	void testRead() throws Exception {
		// given
		SupplierItemReader<String> supplierItemReader = new SupplierItemReader<>(supplier);

		// when & then
		Assertions.assertEquals("foo1", supplierItemReader.read());
		Assertions.assertEquals("foo2", supplierItemReader.read());
		Assertions.assertNull(supplierItemReader.read());
	}

}