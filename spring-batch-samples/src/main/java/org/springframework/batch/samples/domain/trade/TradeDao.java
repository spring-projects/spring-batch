/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

/**
 * Interface for writing a Trade object to an arbitrary output.
 *
 * @author Robert Kasanicky
 */
public interface TradeDao {

	/*
	 * Write a trade object to some kind of output, different implementations can write to
	 * file, database etc.
	 */
	void writeTrade(Trade trade);

}
