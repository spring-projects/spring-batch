/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.mssqlserver.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Integration tests for SQLServer migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 */
@Tag("migration")
@Testcontainers(disabledWithoutDocker = true)
class SQLServerMigrationScriptIntegrationTests {

	@Container
	public static MSSQLServerContainer sqlserver = new MSSQLServerContainer(
			DockerImageName.parse("mcr.microsoft.com/mssql/server:2022-latest"))
		.acceptLicense();

	@Test
	void migrationScriptShouldBeValid() {
		SQLServerDataSource datasource = createDataSource();
		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/test/resources/org/springframework/batch/core/repository/migration/schema-sqlserver-v5.2.sql"));
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-sqlserver.sql"));
		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	private SQLServerDataSource createDataSource() {
		SQLServerDataSource datasource = new SQLServerDataSource();
		datasource.setURL(sqlserver.getJdbcUrl());
		datasource.setUser(sqlserver.getUsername());
		datasource.setPassword(sqlserver.getPassword());
		return datasource;
	}

}
