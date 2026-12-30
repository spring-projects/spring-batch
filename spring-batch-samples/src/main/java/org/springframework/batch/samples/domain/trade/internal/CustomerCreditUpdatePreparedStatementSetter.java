/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.domain.trade.internal;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.springframework.batch.infrastructure.item.database.ItemPreparedStatementSetter;
import org.springframework.batch.samples.domain.trade.CustomerCredit;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CustomerCreditUpdatePreparedStatementSetter implements ItemPreparedStatementSetter<CustomerCredit> {

	public static final BigDecimal FIXED_AMOUNT = new BigDecimal(1000);

	@Override
	public void setValues(CustomerCredit customerCredit, PreparedStatement ps) throws SQLException {
		ps.setBigDecimal(1, customerCredit.getCredit().add(FIXED_AMOUNT));
		ps.setLong(2, customerCredit.getId());
	}

}
