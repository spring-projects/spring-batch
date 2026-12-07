/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.batch.samples.domain.trade.CustomerDebit;
import org.springframework.jdbc.core.RowMapper;

public class CustomerDebitRowMapper implements RowMapper<CustomerDebit> {

	public static final String CUSTOMER_COLUMN = "customer";

	public static final String PRICE_COLUMN = "price";

	@Override
	public CustomerDebit mapRow(ResultSet rs, int ignoredRowNumber) throws SQLException {
		CustomerDebit customerDebit = new CustomerDebit();

		customerDebit.setName(rs.getString(CUSTOMER_COLUMN));
		customerDebit.setDebit(rs.getBigDecimal(PRICE_COLUMN));

		return customerDebit;
	}

}
