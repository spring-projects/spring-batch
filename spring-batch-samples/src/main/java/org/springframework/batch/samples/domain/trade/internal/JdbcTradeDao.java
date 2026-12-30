/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.batch.samples.domain.trade.Trade;
import org.springframework.batch.samples.domain.trade.TradeDao;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.incrementer.DataFieldMaxValueIncrementer;

/**
 * Writes a Trade object to a database
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 */
public class JdbcTradeDao implements TradeDao {

	private final Log log = LogFactory.getLog(JdbcTradeDao.class);

	/**
	 * template for inserting a row
	 */
	private static final String INSERT_TRADE_RECORD = "INSERT INTO TRADE (id, version, isin, quantity, price, customer) VALUES (?, 0, ?, ? ,?, ?)";

	/**
	 * handles the processing of SQL query
	 */
	private JdbcOperations jdbcTemplate;

	/**
	 * database is not expected to be setup for auto increment
	 */
	private DataFieldMaxValueIncrementer incrementer;

	/**
	 * @see TradeDao
	 */
	@Override
	public void writeTrade(Trade trade) {
		Long id = incrementer.nextLongValue();
		if (log.isDebugEnabled()) {
			log.debug("Processing: " + trade);
		}
		jdbcTemplate.update(INSERT_TRADE_RECORD, id, trade.getIsin(), trade.getQuantity(), trade.getPrice(),
				trade.getCustomer());
	}

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public void setIncrementer(DataFieldMaxValueIncrementer incrementer) {
		this.incrementer = incrementer;
	}

}
