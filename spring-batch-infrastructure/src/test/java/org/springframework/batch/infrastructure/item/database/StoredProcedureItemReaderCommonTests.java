/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.hsqldb.types.Types;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ReaderNotOpenException;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.jdbc.core.SqlParameter;

import static org.junit.jupiter.api.Assertions.assertThrows;

@Disabled("see FIXME in init-foo-schema.sql")
class StoredProcedureItemReaderCommonTests extends AbstractDatabaseItemStreamItemReaderTests {

	@Override
	protected ItemReader<Foo> getItemReader() throws Exception {
		StoredProcedureItemReader<Foo> result = new StoredProcedureItemReader<>(getDataSource(), "read_foos",
				new FooRowMapper());
		result.setVerifyCursorPosition(false);
		return result;
	}

	@Override
	protected void initializeContext() {
		ctx = new ClassPathXmlApplicationContext("data-source-context.xml");
	}

	@Test
	void testRestartWithDriverSupportsAbsolute() throws Exception {
		testedAsStream().close();
		tested = getItemReader();
		((StoredProcedureItemReader<Foo>) tested).setDriverSupportsAbsolute(true);
		testedAsStream().open(executionContext);
		testedAsStream().close();
		testedAsStream().open(executionContext);
		testRestart();
	}

	@Override
	protected void pointToEmptyInput(ItemReader<Foo> tested) throws Exception {
		StoredProcedureItemReader<Foo> reader = (StoredProcedureItemReader<Foo>) tested;
		reader.close();
		reader.setDataSource(getDataSource());
		reader.setProcedureName("read_some_foos");
		reader.setParameters(new SqlParameter[] { new SqlParameter("from_id", Types.NUMERIC),
				new SqlParameter("to_id", Types.NUMERIC) });
		reader.setPreparedStatementSetter(ps -> {
			ps.setInt(1, 1000);
			ps.setInt(2, 1001);
		});
		reader.setRowMapper(new FooRowMapper());
		reader.setVerifyCursorPosition(false);
		reader.open(new ExecutionContext());
	}

	@Test
	void testReadBeforeOpen() throws Exception {
		testedAsStream().close();
		tested = getItemReader();
		assertThrows(ReaderNotOpenException.class, tested::read);
	}

}
