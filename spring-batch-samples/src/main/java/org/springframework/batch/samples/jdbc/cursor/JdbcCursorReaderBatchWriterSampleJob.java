/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.jdbc.cursor;

import javax.sql.DataSource;

import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.samples.domain.trade.CustomerCredit;
import org.springframework.batch.samples.domain.trade.internal.CustomerCreditRowMapper;
import org.springframework.batch.samples.jdbc.JdbcReaderBatchWriterSampleJob;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Mahmoud Ben Hassine
 */
@Configuration
public class JdbcCursorReaderBatchWriterSampleJob extends JdbcReaderBatchWriterSampleJob {

	@Bean
	public JdbcCursorItemReader<CustomerCredit> itemReader(DataSource dataSource) {
		String sql = "select ID, NAME, CREDIT from CUSTOMER";
		return new JdbcCursorItemReaderBuilder<CustomerCredit>().name("customerReader")
			.dataSource(dataSource)
			.sql(sql)
			.rowMapper(new CustomerCreditRowMapper())
			.build();
	}

}
