/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import oracle.jdbc.pool.OracleDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Integration tests for Oracle migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 */
@Tag("migration")
@Testcontainers(disabledWithoutDocker = true)
class OracleMigrationScriptIntegrationTests {

	@Container
	public static OracleContainer oracle = new OracleContainer(DockerImageName.parse("gvenzl/oracle-xe"));

	@Test
	void migrationScriptShouldBeValid() throws Exception {
		OracleDataSource datasource = createDataSource();

		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/test/resources/org/springframework/batch/core/repository/migration/schema-oracle-v5.2.sql"));
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-oracle.sql"));
		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	private OracleDataSource createDataSource() throws Exception {
		OracleDataSource datasource = new OracleDataSource();
		datasource.setURL(oracle.getJdbcUrl());
		datasource.setUser(oracle.getUsername());
		datasource.setPassword(oracle.getPassword());
		return datasource;
	}

}
