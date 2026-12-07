/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.resource;

import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ArgumentPreparedStatementSetter;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringJUnitConfig(locations = "classpath:data-source-context.xml")
public class JdbcCursorItemReaderPreparedStatementIntegrationTests {

	JdbcCursorItemReader<Foo> itemReader;

	private DataSource dataSource;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@BeforeEach
	void onSetUpInTransaction() {

		itemReader = new JdbcCursorItemReader<>(dataSource,
				"select ID, NAME, VALUE from T_FOOS where ID > ? and ID < ?", new FooRowMapper());
		itemReader.setIgnoreWarnings(true);
		itemReader.setVerifyCursorPosition(true);
		itemReader.setFetchSize(10);
		itemReader.setMaxRows(100);
		itemReader.setQueryTimeout(1000);
		itemReader.setSaveState(true);
		List<Long> parameters = new ArrayList<>();
		parameters.add(1L);
		parameters.add(4L);
		ArgumentPreparedStatementSetter pss = new ArgumentPreparedStatementSetter(parameters.toArray());

		itemReader.setPreparedStatementSetter(pss);
	}

	@Transactional
	@Test
	void testRead() throws Exception {
		itemReader.open(new ExecutionContext());
		Foo foo = itemReader.read();
		assertEquals(2, foo.getId());
		foo = itemReader.read();
		assertEquals(3, foo.getId());
		assertNull(itemReader.read());
	}

}
