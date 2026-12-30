/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.jdbc.core.RowMapper;

public class FooRowMapper implements RowMapper<Foo> {

	@Override
	public Foo mapRow(ResultSet rs, int rowNum) throws SQLException {

		Foo foo = new Foo();
		foo.setId(rs.getInt(1));
		foo.setName(rs.getString(2));
		foo.setValue(rs.getInt(3));

		return foo;
	}

}
