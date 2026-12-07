/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.sample.Foo;

/**
 * Tests for {@link JdbcCursorItemReader}
 *
 * @author Robert Kasanicky
 */
class JdbcCursorItemReaderIntegrationTests extends AbstractGenericDataSourceItemReaderIntegrationTests {

	@Override
	protected ItemReader<Foo> createItemReader() {
		JdbcCursorItemReader<Foo> result = new JdbcCursorItemReader<>(dataSource, "select ID, NAME, VALUE from T_FOOS",
				new FooRowMapper());
		result.setIgnoreWarnings(true);
		result.setVerifyCursorPosition(true);
		result.setFetchSize(10);
		result.setMaxRows(100);
		result.setQueryTimeout(1000);
		result.setSaveState(true);

		return result;
	}

}
