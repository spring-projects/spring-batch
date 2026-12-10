/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.database.Order;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Henning Pöttker
 * @author Yanming Zhou
 */
abstract class AbstractPagingQueryProviderIntegrationTests {

	private final JdbcClient jdbcClient;

	private final AbstractSqlPagingQueryProvider queryProvider;

	AbstractPagingQueryProviderIntegrationTests(DataSource dataSource, AbstractSqlPagingQueryProvider queryProvider) {
		this.jdbcClient = JdbcClient.create(dataSource);
		this.queryProvider = queryProvider;
	}

	@Test
	void testWithoutGrouping() {
		queryProvider.setSelectClause("ID, STRING");
		queryProvider.setFromClause("TEST_TABLE");
		Map<String, Order> sortKeys = new HashMap<>();
		sortKeys.put("ID", Order.ASCENDING);
		queryProvider.setSortKeys(sortKeys);

		List<Item> firstPage = jdbcClient.sql(queryProvider.generateFirstPageQuery(2)).query(MAPPER).list();
		assertEquals(List.of(new Item(1, "Spring"), new Item(2, "Batch")), firstPage);

		List<Item> secondPage = jdbcClient.sql(queryProvider.generateRemainingPagesQuery(2))
			.param(1, 2)
			.query(MAPPER)
			.list();
		assertEquals(List.of(new Item(3, "Infrastructure")), secondPage);
	}

	@Test
	void testWithGrouping() {
		queryProvider.setSelectClause("STRING");
		queryProvider.setFromClause("GROUPING_TEST_TABLE");
		queryProvider.setGroupClause("STRING");
		Map<String, Order> sortKeys = new HashMap<>();
		sortKeys.put("STRING", Order.ASCENDING);
		queryProvider.setSortKeys(sortKeys);

		List<String> firstPage = jdbcClient.sql(queryProvider.generateFirstPageQuery(2)).query(String.class).list();
		assertEquals(List.of("Batch", "Infrastructure"), firstPage);

		List<String> secondPage = jdbcClient.sql(queryProvider.generateRemainingPagesQuery(2))
			.param(1, "Infrastructure")
			.query(String.class)
			.list();
		assertEquals(List.of("Spring"), secondPage);
	}

	private record Item(Integer id, String string) {
	}

	private static final RowMapper<Item> MAPPER = (rs, rowNum) -> new Item(rs.getInt("id"), rs.getString("string"));

}
