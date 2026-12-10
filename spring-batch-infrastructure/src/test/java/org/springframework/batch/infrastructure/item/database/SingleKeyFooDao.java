/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

public class SingleKeyFooDao implements FooDao {

	private final JdbcClient jdbcClient;

	public SingleKeyFooDao(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@Override
	public Foo getFoo(Object key) {

		RowMapper<Foo> fooMapper = (rs, rowNum) -> {
			Foo foo = new Foo();
			foo.setId(rs.getInt(1));
			foo.setName(rs.getString(2));
			foo.setValue(rs.getInt(3));
			return foo;
		};

		return jdbcClient.sql("SELECT ID, NAME, VALUE from T_FOOS where ID = ?")
			.param(1, key)
			.query(fooMapper)
			.single();

	}

}
