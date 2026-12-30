/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.domain.trade.internal.validator;

import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import org.springframework.batch.samples.domain.trade.Trade;

/**
 * @author Michael Minella
 */
public class TradeValidator implements Validator {

	@Override
	public boolean supports(Class<?> clazz) {
		return clazz.equals(Trade.class);
	}

	@Override
	public void validate(Object target, Errors errors) {
		Trade trade = (Trade) target;

		if (trade.getIsin().length() >= 13) {
			errors.rejectValue("isin", "isin_length");
		}
	}

}
