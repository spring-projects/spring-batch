/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

/**
 * Interface for writing {@link CustomerDebitDao} object to arbitrary output.
 *
 * @author Robert.Kasanicky
 */
public interface CustomerDebitDao {

	void write(CustomerDebit customerDebit);

}
