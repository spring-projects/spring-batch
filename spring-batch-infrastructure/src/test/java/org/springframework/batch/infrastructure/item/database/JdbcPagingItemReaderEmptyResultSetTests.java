/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Collections;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.database.JdbcPagingItemReader;
import org.springframework.batch.infrastructure.item.database.Order;
import org.springframework.batch.infrastructure.item.database.support.HsqlPagingQueryProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(locations = "JdbcPagingItemReaderCommonTests-context.xml")
class JdbcPagingItemReaderEmptyResultSetTests {

	private static final int PAGE_SIZE = 2;

	private static final int EMPTY_READS = PAGE_SIZE + 1;

	@Autowired
	private DataSource dataSource;

	@Test
	void testMultiplePageReadsOnEmptyResultSet() throws Exception {
		final ItemReader<Long> reader = getItemReader();
		for (int i = 0; i < EMPTY_READS; i++) {
			assertNull(reader.read());
		}
	}

	private ItemReader<Long> getItemReader() throws Exception {
		HsqlPagingQueryProvider queryProvider = new HsqlPagingQueryProvider();
		queryProvider.setSelectClause("select ID");
		queryProvider.setFromClause("from T_FOOS");
		queryProvider.setWhereClause("1 = 0");
		queryProvider.setSortKeys(Collections.singletonMap("ID", Order.ASCENDING));
		JdbcPagingItemReader<Long> reader = new JdbcPagingItemReader<>(dataSource, queryProvider);
		reader.setRowMapper(new SingleColumnRowMapper<>());
		reader.setPageSize(PAGE_SIZE);
		reader.afterPropertiesSet();
		reader.setSaveState(false);

		return reader;
	}

}
