/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Integration tests for PostgreSQL migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 */
@Tag("migration")
@Testcontainers(disabledWithoutDocker = true)
class PostgreSQLMigrationScriptIntegrationTests {

	@Container
	public static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:18.1"));

	@Test
	void migrationScriptShouldBeValid() {
		PGSimpleDataSource datasource = createDataSource();
		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/test/resources/org/springframework/batch/core/repository/migration/schema-postgresql-v5.2.sql"));
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-postgresql.sql"));
		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	private PGSimpleDataSource createDataSource() {
		PGSimpleDataSource datasource = new PGSimpleDataSource();
		datasource.setURL(postgres.getJdbcUrl());
		datasource.setUser(postgres.getUsername());
		datasource.setPassword(postgres.getPassword());
		return datasource;
	}

}
