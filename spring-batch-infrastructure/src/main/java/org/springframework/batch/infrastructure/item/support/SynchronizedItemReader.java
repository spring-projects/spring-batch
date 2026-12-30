/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.batch.infrastructure.item.ItemReader;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

/**
 * This is an {@link ItemReader} decorator with a synchronized {@link ItemReader#read}
 * method. This decorator is useful when using a non thread-safe item reader in a
 * multi-threaded step.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.1.0
 * @param <T> type of objects to read
 */
public class SynchronizedItemReader<T> implements ItemReader<T> {

	private final ItemReader<T> delegate;

	private final Lock lock = new ReentrantLock();

	public SynchronizedItemReader(ItemReader<T> delegate) {
		Assert.notNull(delegate, "The delegate must not be null");
		this.delegate = delegate;
	}

	/**
	 * This method delegates to the {@code read} method of the delegate and is
	 * synchronized with a lock.
	 */
	@Override
	public @Nullable T read() throws Exception {
		this.lock.lock();
		try {
			return this.delegate.read();
		}
		finally {
			this.lock.unlock();
		}
	}

}
