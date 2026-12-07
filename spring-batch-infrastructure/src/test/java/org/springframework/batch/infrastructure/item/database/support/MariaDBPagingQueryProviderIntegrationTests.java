/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import javax.sql.DataSource;

import org.mariadb.jdbc.MariaDbDataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_CLASS;

/**
 * @author Henning Pöttker
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringJUnitConfig
@Sql(scripts = "query-provider-fixture.sql", executionPhase = BEFORE_TEST_CLASS)
class MariaDBPagingQueryProviderIntegrationTests extends AbstractPagingQueryProviderIntegrationTests {

	// TODO find the best way to externalize and manage image versions
	private static final DockerImageName MARIADB_IMAGE = DockerImageName.parse("mariadb:11.8.2");

	@Container
	public static MariaDBContainer mariaDBContainer = new MariaDBContainer(MARIADB_IMAGE);

	MariaDBPagingQueryProviderIntegrationTests(@Autowired DataSource dataSource) {
		super(dataSource, new MySqlPagingQueryProvider());
	}

	@Configuration
	static class TestConfiguration {

		@Bean
		public DataSource dataSource() throws Exception {
			MariaDbDataSource datasource = new MariaDbDataSource();
			datasource.setUrl(mariaDBContainer.getJdbcUrl());
			datasource.setUser(mariaDBContainer.getUsername());
			datasource.setPassword(mariaDBContainer.getPassword());
			return datasource;
		}

	}

}
