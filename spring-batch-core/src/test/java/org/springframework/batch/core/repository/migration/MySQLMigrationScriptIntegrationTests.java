/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.migration;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Integration tests for Mysql migration script for v6.0
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 */
@Disabled("On purpose, not part of the CI build. Used on demand to validate migration scripts.")
@Testcontainers(disabledWithoutDocker = true)
class MySQLMigrationScriptIntegrationTests {

	@Container
	public static MySQLContainer mysql = new MySQLContainer(DockerImageName.parse("mysql:9.2.0"));

	@Test
	void migrationScriptShouldBeValid() {
		MysqlDataSource datasource = createDataSource();
		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/test/resources/org/springframework/batch/core/repository/migration/schema-mysql-v5.2.sql"));
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-mysql.sql"));
		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	private MysqlDataSource createDataSource() {
		MysqlDataSource datasource = new MysqlDataSource();
		datasource.setURL(mysql.getJdbcUrl());
		datasource.setUser(mysql.getUsername());
		datasource.setPassword(mysql.getPassword());
		return datasource;
	}

}
