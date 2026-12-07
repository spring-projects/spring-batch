/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

import java.math.BigDecimal;

/**
 * @author Lucas Ward
 *
 */
public interface CustomerDao {

	CustomerCredit getCustomerByName(String name);

	void insertCustomer(String name, BigDecimal credit);

	void updateCustomer(String name, BigDecimal credit);

}
