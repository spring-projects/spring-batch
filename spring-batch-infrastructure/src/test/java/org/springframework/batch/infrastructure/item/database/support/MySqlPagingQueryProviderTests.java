/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.batch.infrastructure.item.database.Order;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Thomas Risberg
 * @author Michael Minella
 */
class MySqlPagingQueryProviderTests extends AbstractSqlPagingQueryProviderTests {

	MySqlPagingQueryProviderTests() {
		pagingQueryProvider = new MySqlPagingQueryProvider();
	}

	@Test
	@Override
	void testGenerateFirstPageQuery() {
		String sql = "SELECT id, name, age FROM foo WHERE bar = 1 ORDER BY id ASC LIMIT 100";
		String s = pagingQueryProvider.generateFirstPageQuery(pageSize);
		assertEquals(sql, s);
	}

	@Test
	@Override
	void testGenerateRemainingPagesQuery() {
		String sql = "SELECT id, name, age FROM foo WHERE (bar = 1) AND ((id > ?)) ORDER BY id ASC LIMIT 100";
		String s = pagingQueryProvider.generateRemainingPagesQuery(pageSize);
		assertEquals(sql, s);
	}

	@Override
	@Test
	void testGenerateFirstPageQueryWithGroupBy() {
		pagingQueryProvider.setGroupClause("dep");
		String sql = "SELECT id, name, age FROM foo WHERE bar = 1 GROUP BY dep ORDER BY id ASC LIMIT 100";
		String s = pagingQueryProvider.generateFirstPageQuery(pageSize);
		assertEquals(sql, s);
	}

	@Test
	void testRemainingPagesWithAliasedSortKey() {
		pagingQueryProvider.setSelectClause("DISTINCT user_id AS id, name");
		String sql = "SELECT DISTINCT user_id AS id, name FROM foo WHERE (bar = 1) AND ((user_id > ?)) ORDER BY id ASC LIMIT 100";
		assertEquals(sql, pagingQueryProvider.generateRemainingPagesQuery(pageSize));
	}

	@Test
	void testRemainingPagesWithAliasedSortKeyInGroupedQuery() {
		pagingQueryProvider.setSelectClause("user_id AS id");
		pagingQueryProvider.setGroupClause("user_id");
		String sql = "SELECT *  FROM (SELECT user_id AS id FROM foo WHERE bar = 1 GROUP BY user_id) AS MAIN_QRY WHERE ((id > ?)) ORDER BY id ASC LIMIT 100";
		assertEquals(sql, pagingQueryProvider.generateRemainingPagesQuery(pageSize));
	}

	@ParameterizedTest
	@ValueSource(strings = { "'a, user_id AS id, b' AS label, id", "id, user_id AS id" })
	void testRemainingPagesWithoutUnambiguousColumnAlias(String selectClause) {
		pagingQueryProvider.setSelectClause(selectClause);
		String sql = "SELECT " + selectClause + " FROM foo WHERE (bar = 1) AND ((id > ?)) ORDER BY id ASC LIMIT 100";
		assertEquals(sql, pagingQueryProvider.generateRemainingPagesQuery(pageSize));
	}

	@Override
	@Test
	void testGenerateRemainingPagesQueryWithGroupBy() {
		pagingQueryProvider.setGroupClause("dep");
		String sql = "SELECT *  FROM (SELECT id, name, age FROM foo WHERE bar = 1 GROUP BY dep) AS MAIN_QRY WHERE ((id > ?)) ORDER BY id ASC LIMIT 100";
		String s = pagingQueryProvider.generateRemainingPagesQuery(pageSize);
		assertEquals(sql, s);
	}

	@Test
	void testFirstPageSqlWithAliases() {
		Map<String, Order> sorts = new HashMap<>();
		sorts.put("owner.id", Order.ASCENDING);

		this.pagingQueryProvider = new MySqlPagingQueryProvider();
		this.pagingQueryProvider.setSelectClause("SELECT owner.id as ownerid, first_name, last_name, dog_name ");
		this.pagingQueryProvider.setFromClause("FROM dog_owner owner INNER JOIN dog ON owner.id = dog.id ");
		this.pagingQueryProvider.setSortKeys(sorts);

		String firstPage = this.pagingQueryProvider.generateFirstPageQuery(5);
		String remainingPagesQuery = this.pagingQueryProvider.generateRemainingPagesQuery(5);

		assertEquals(
				"SELECT owner.id as ownerid, first_name, last_name, dog_name FROM dog_owner owner INNER JOIN dog ON owner.id = dog.id ORDER BY owner.id ASC LIMIT 5",
				firstPage);
		assertEquals(
				"SELECT owner.id as ownerid, first_name, last_name, dog_name FROM dog_owner owner INNER JOIN dog ON owner.id = dog.id WHERE ((owner.id > ?)) ORDER BY owner.id ASC LIMIT 5",
				remainingPagesQuery);
	}

	@Override
	String getFirstPageSqlWithMultipleSortKeys() {
		return "SELECT id, name, age FROM foo WHERE bar = 1 ORDER BY name ASC, id DESC LIMIT 100";
	}

	@Override
	String getRemainingSqlWithMultipleSortKeys() {
		return "SELECT id, name, age FROM foo WHERE (bar = 1) AND ((name > ?) OR (name = ? AND id < ?)) ORDER BY name ASC, id DESC LIMIT 100";
	}

}
