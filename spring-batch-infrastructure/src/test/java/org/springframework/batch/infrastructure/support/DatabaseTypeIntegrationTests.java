/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.support;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.support.DatabaseType;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
class DatabaseTypeIntegrationTests {

	@Test
	void testH2() throws Exception {
		DataSource dataSource = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
			.generateUniqueName(true)
			.build();
		assertEquals(DatabaseType.H2, DatabaseType.fromMetaData(dataSource));
		dataSource.getConnection();
	}

	@Test
	void testDerby() throws Exception {
		DataSource dataSource = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.DERBY)
			.generateUniqueName(true)
			.build();
		assertEquals(DatabaseType.DERBY, DatabaseType.fromMetaData(dataSource));
		dataSource.getConnection();
	}

}
