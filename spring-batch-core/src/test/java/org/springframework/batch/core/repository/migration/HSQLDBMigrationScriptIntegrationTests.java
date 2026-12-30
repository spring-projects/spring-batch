/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * Integration tests for HSQLDB migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 */
@Tag("migration")
class HSQLDBMigrationScriptIntegrationTests {

	@Test
	void migrationScriptShouldBeValid() {
		EmbeddedDatabase datasource = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.HSQL)
			.addScript(
					"file:src/test/resources/org/springframework/batch/core/repository/migration/schema-hsqldb-v5.2.sql")
			.build();

		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-hsqldb.sql"));

		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

}
