/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.test.jdbc.JdbcTestUtils;

/**
 * @author Luke Taylor
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 */
class SqliteMaxValueIncrementerTests {

	static String dbFile;
	static SimpleDriverDataSource dataSource;
	static JdbcClient jdbcClient;

	@BeforeAll
	static void setUp() {
		dbFile = System.getProperty("java.io.tmpdir") + File.separator + "batch_sqlite_inc.db";
		dataSource = new SimpleDriverDataSource();
		dataSource.setDriverClass(org.sqlite.JDBC.class);
		dataSource.setUrl("jdbc:sqlite:" + dbFile);
		jdbcClient = JdbcClient.create(dataSource);
		jdbcClient.sql("create table max_value (id integer primary key autoincrement)").update();
	}

	@AfterAll
	static void removeDbFile() {
		File db = new File(dbFile);
		if (db.exists()) {
			db.delete();
		}
		dataSource = null;
		jdbcClient = null;
	}

	@Test
	void testNextKey() {
		SqliteMaxValueIncrementer mvi = new SqliteMaxValueIncrementer(dataSource, "max_value", "id");
		assertEquals(1, mvi.getNextKey());
		assertEquals(2, mvi.getNextKey());
		assertEquals(3, mvi.getNextKey());
		assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcClient, "max_value"));
	}

}
