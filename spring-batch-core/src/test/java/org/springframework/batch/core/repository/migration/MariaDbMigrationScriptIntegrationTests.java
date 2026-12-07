/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mariadb.jdbc.MariaDbDataSource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.sql.SQLException;

/**
 * Integration tests for MariaDB migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Andrii Hrytsiuk
 */
@Tag("migration")
@Testcontainers(disabledWithoutDocker = true)
class MariaDbMigrationScriptIntegrationTests {

	@Container
	public static MariaDBContainer mariadb = new MariaDBContainer(DockerImageName.parse("mariadb:11.8.2"));

	@Test
	void migrationScriptShouldBeValid() throws SQLException {
		MariaDbDataSource datasource = createDataSource();
		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/test/resources/org/springframework/batch/core/repository/migration/schema-mariadb-v5.2.sql"));
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-mariadb.sql"));
		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	private MariaDbDataSource createDataSource() throws SQLException {
		MariaDbDataSource datasource = new MariaDbDataSource();
		datasource.setUrl(mariadb.getJdbcUrl());
		datasource.setUser(mariadb.getUsername());
		datasource.setPassword(mariadb.getPassword());
		return datasource;
	}

}
