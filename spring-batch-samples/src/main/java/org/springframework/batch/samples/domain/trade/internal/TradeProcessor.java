/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.validator.ValidationException;
import org.springframework.batch.samples.domain.trade.Trade;

/**
 * Processes the Trade - throwing validation errors if necessary.
 */
public class TradeProcessor implements ItemProcessor<Trade, Trade> {

	private int failure = -1;

	private int index = 0;

	private Trade failedItem = null;

	/**
	 * Public setter for the index on which failure should occur.
	 * @param failure the failure to set
	 */
	public void setValidationFailure(int failure) {
		this.failure = failure;
	}

	@Override
	public @Nullable Trade process(Trade item) throws Exception {
		if ((failedItem == null && index++ == failure) || (failedItem != null && failedItem.equals(item))) {
			failedItem = item;
			throw new ValidationException("Some bad data for " + failedItem);
		}
		return item;
	}

}
