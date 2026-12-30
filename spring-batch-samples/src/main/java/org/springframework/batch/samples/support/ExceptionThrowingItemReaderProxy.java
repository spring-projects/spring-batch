/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.support;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.core.job.UnexpectedJobExecutionException;
import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Hacked {@link ItemReader} that throws exception on a given record number (useful for
 * testing restart).
 *
 * @author Robert Kasanicky
 * @author Lucas Ward
 *
 */
public class ExceptionThrowingItemReaderProxy<T> implements ItemReader<T> {

	private int counter = 0;

	private int throwExceptionOnRecordNumber = 4;

	private ItemReader<T> delegate;

	/**
	 * @param throwExceptionOnRecordNumber The number of record on which exception should
	 * be thrown
	 */
	public void setThrowExceptionOnRecordNumber(int throwExceptionOnRecordNumber) {
		this.throwExceptionOnRecordNumber = throwExceptionOnRecordNumber;
	}

	@Override
	public @Nullable T read() throws Exception {

		counter++;
		if (counter == throwExceptionOnRecordNumber) {
			throw new UnexpectedJobExecutionException("Planned failure on count=" + counter);
		}

		return delegate.read();
	}

	public void setDelegate(ItemReader<T> delegate) {
		this.delegate = delegate;
	}

}
