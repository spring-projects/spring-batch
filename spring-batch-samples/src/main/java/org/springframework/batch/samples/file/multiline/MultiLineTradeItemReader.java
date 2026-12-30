/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.multiline;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemStream;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.util.Assert;

/**
 * @author Dan Garrette
 * @author Mahmoud Ben Hassine
 * @since 2.0
 */
public class MultiLineTradeItemReader implements ItemReader<Trade>, ItemStream {

	private FlatFileItemReader<FieldSet> delegate;

	/**
	 * @see ItemReader#read()
	 */
	@Override
	public @Nullable Trade read() throws Exception {
		Trade t = null;

		for (FieldSet line; (line = this.delegate.read()) != null;) {
			String prefix = line.readString(0);
			switch (prefix) {
				case "BEGIN" -> t = new Trade(); // Record must start with 'BEGIN'
				case "INFO" -> {
					Assert.notNull(t, "No 'BEGIN' was found.");
					t.setIsin(line.readString(1));
					t.setCustomer(line.readString(2));
				}
				case "AMNT" -> {
					Assert.notNull(t, "No 'BEGIN' was found.");
					t.setQuantity(line.readInt(1));
					t.setPrice(line.readBigDecimal(2));
				}
				case "END" -> {
					return t; // Record must end with 'END'
				}
			}
		}
		Assert.isNull(t, "No 'END' was found.");
		return null;
	}

	public void setDelegate(FlatFileItemReader<FieldSet> delegate) {
		this.delegate = delegate;
	}

	@Override
	public void close() throws ItemStreamException {
		this.delegate.close();
	}

	@Override
	public void open(ExecutionContext executionContext) throws ItemStreamException {
		this.delegate.open(executionContext);
	}

	@Override
	public void update(ExecutionContext executionContext) throws ItemStreamException {
		this.delegate.update(executionContext);
	}

}
