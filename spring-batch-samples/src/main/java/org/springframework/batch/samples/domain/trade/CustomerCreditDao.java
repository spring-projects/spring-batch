/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

/**
 * Interface for writing customer's credit information to output.
 *
 * @author Robert Kasanicky
 */
public interface CustomerCreditDao {

	void writeCredit(CustomerCredit customerCredit) throws Exception;

}
