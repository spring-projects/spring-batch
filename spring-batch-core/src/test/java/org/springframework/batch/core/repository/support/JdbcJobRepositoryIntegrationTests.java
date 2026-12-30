/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.support;

import org.springframework.batch.infrastructure.support.DatabaseType;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Repository tests using JDBC DAOs (rather than mocks).
 *
 * @author Yanming Zhou
 **/
@SpringJUnitConfig(locations = "/org/springframework/batch/core/repository/dao/jdbc/sql-dao-test.xml")
public class JdbcJobRepositoryIntegrationTests extends AbstractJobRepositoryIntegrationTests {

	@Autowired
	private DataSource dataSource;

	@BeforeEach
	public void setUp() throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			ScriptUtils.executeSqlScript(connection,
					new FileSystemResource("src/main/resources/" + DatabaseType.HSQL.getProductSchemaDrop()));
			ScriptUtils.executeSqlScript(connection,
					new FileSystemResource("src/main/resources/" + DatabaseType.HSQL.getProductSchema()));
		}
	}

}
