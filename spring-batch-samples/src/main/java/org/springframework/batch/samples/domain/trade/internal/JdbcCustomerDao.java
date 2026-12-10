/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.batch.samples.domain.trade.CustomerCredit;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.samples.domain.trade.CustomerDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;

import javax.sql.DataSource;

/**
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 *
 */
public class JdbcCustomerDao implements CustomerDao {

	private static final String GET_CUSTOMER_BY_NAME = "SELECT ID, NAME, CREDIT from CUSTOMER where NAME = ?";

	private static final String INSERT_CUSTOMER = "INSERT into CUSTOMER(ID, NAME, CREDIT) values(?,?,?)";

	private static final String UPDATE_CUSTOMER = "UPDATE CUSTOMER set CREDIT = ? where NAME = ?";

	private DataFieldMaxValueIncrementer incrementer;

	private JdbcClient jdbcClient;

	public void setIncrementer(DataFieldMaxValueIncrementer incrementer) {
		this.incrementer = incrementer;
	}

	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@Override
	public @Nullable CustomerCredit getCustomerByName(String name) {

		List<CustomerCredit> customers = jdbcClient.sql(GET_CUSTOMER_BY_NAME).param(1, name).query((rs, rowNum) -> {
			CustomerCredit customer = new CustomerCredit();
			customer.setName(rs.getString("NAME"));
			customer.setId(rs.getInt("ID"));
			customer.setCredit(rs.getBigDecimal("CREDIT"));
			return customer;
		}).list();

		if (customers.size() == 0) {
			return null;
		}
		else {
			return customers.get(0);
		}

	}

	@Override
	public void insertCustomer(String name, BigDecimal credit) {

		jdbcClient.sql(INSERT_CUSTOMER).params(incrementer.nextIntValue(), name, credit).update();
	}

	@Override
	public void updateCustomer(String name, BigDecimal credit) {
		jdbcClient.sql(UPDATE_CUSTOMER).params(credit, name).update();
	}

}
