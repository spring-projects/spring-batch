/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.function;

import java.util.function.Supplier;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.util.Assert;

/**
 * Adapter for a {@link Supplier} to an {@link ItemReader}.
 *
 * @param <T> type of items to read
 * @author Mahmoud Ben Hassine
 * @since 5.2
 */
public class SupplierItemReader<T> implements ItemReader<T> {

	private final Supplier<T> supplier;

	/**
	 * Create a new {@link SupplierItemReader}.
	 * @param supplier the supplier to use to read items. Must not be {@code null}.
	 */
	public SupplierItemReader(Supplier<T> supplier) {
		Assert.notNull(supplier, "A supplier is required");
		this.supplier = supplier;
	}

	@Override
	public T read() throws Exception {
		return this.supplier.get();
	}

}