/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.support;

import java.sql.Connection;

import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Repository tests using JDBC DAOs and legacy schema.
 *
 * @author Thomas Risberg
 * @author Mahmoud Ben Hassine
 **/
@SpringJUnitConfig
@DirtiesContext
public class JdbcJobRepositoryLegacySchemaIntegrationTests extends AbstractJobRepositoryIntegrationTests {

	@Autowired
	private DataSource dataSource;

	@BeforeEach
	public void setUp() throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			ScriptUtils.executeSqlScript(connection,
					new FileSystemResource("src/test/resources/schema-drop-hsqldb-legacy.sql"));
			ScriptUtils.executeSqlScript(connection,
					new FileSystemResource("src/test/resources/schema-hsqldb-legacy.sql"));
		}
	}

	@AfterEach
	public void cleanUp() throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			ScriptUtils.executeSqlScript(connection,
					new FileSystemResource("src/test/resources/schema-drop-hsqldb-legacy.sql"));
		}
		System.clearProperty("spring.batch.jdbc.schema.legacy");
	}

	@Configuration
	@EnableJdbcJobRepository
	static class JdbcJobRepositoryLegacyTestConfiguration {

		@Bean
		public DataSource dataSource() {
			BasicDataSource dataSource = new BasicDataSource();
			dataSource.setDriverClassName("org.hsqldb.jdbcDriver");
			dataSource.setUrl("jdbc:hsqldb:mem:test;sql.enforce_strict_size=true;hsqldb.tx=mvcc");
			dataSource.setUsername("sa");
			dataSource.setPassword("");
			return dataSource;
		}

		@Bean
		public JdbcTransactionManager transactionManager(DataSource dataSource) {
			return new JdbcTransactionManager(dataSource);
		}

		@Bean
		public JdbcJobRepositoryFactoryBean jobRepository(DataSource dataSource,
				JdbcTransactionManager transactionManager) throws Exception {
			System.setProperty("spring.batch.jdbc.schema.legacy", "true");
			JdbcJobRepositoryFactoryBean jobRepositoryFactoryBean = new JdbcJobRepositoryFactoryBean();
			jobRepositoryFactoryBean.setDataSource(dataSource);
			jobRepositoryFactoryBean.setTransactionManager(transactionManager);
			return jobRepositoryFactoryBean;
		}

	}

}
