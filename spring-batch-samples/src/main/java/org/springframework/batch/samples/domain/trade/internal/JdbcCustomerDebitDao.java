/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import javax.sql.DataSource;

import org.springframework.batch.samples.domain.trade.CustomerDebit;
import org.springframework.batch.samples.domain.trade.CustomerDebitDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Reduces customer's credit by the provided amount.
 *
 * @author Robert Kasanicky
 * @author Yanming Zhou
 */
public class JdbcCustomerDebitDao implements CustomerDebitDao {

	private static final String UPDATE_CREDIT = "UPDATE CUSTOMER SET credit= credit-? WHERE name=?";

	private JdbcClient jdbcClient;

	@Override
	public void write(CustomerDebit customerDebit) {
		jdbcClient.sql(UPDATE_CREDIT).params(customerDebit.getDebit(), customerDebit.getName()).update();
	}

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

}
