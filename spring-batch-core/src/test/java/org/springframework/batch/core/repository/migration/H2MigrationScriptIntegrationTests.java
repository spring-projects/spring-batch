/*
 * Copyright 2025-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.core.repository.migration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.repository.support.JdbcJobRepositoryFactoryBean;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.jdbc.support.JdbcTransactionManager;

/**
 * Integration tests for H2 migration script for v6.0
 * <p>
 * Excluded from the build by default through the {@code migration} tag. Run it on demand
 * with {@code -Dexcluded.groups= -Dgroups=migration}.
 *
 * @author Jinwoo Bae
 * @author Mahmoud Ben Hassine
 * @author WooSeung Kim
 */
@Tag("migration")
class H2MigrationScriptIntegrationTests {

	@Test
	void migrationScriptShouldBeValid() {
		EmbeddedDatabase datasource = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
			.addScript("file:src/test/resources/org/springframework/batch/core/repository/migration/schema-h2-v5.2.sql")
			.build();

		ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator();
		databasePopulator.addScript(new FileSystemResource(
				"src/main/resources/org/springframework/batch/core/migration/6.0/migration-h2.sql"));

		Assertions.assertDoesNotThrow(() -> databasePopulator.execute(datasource));
	}

	@Test
	void migrationShouldPreserveTheNextJobInstanceId() throws Exception {
		EmbeddedDatabase datasource = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
			.generateUniqueName(true)
			.addScript("file:src/test/resources/org/springframework/batch/core/repository/migration/schema-h2-v5.2.sql")
			.build();
		try {
			JdbcTemplate jdbc = new JdbcTemplate(datasource);
			jdbc.update("""
					INSERT INTO BATCH_JOB_INSTANCE (JOB_INSTANCE_ID, VERSION, JOB_NAME, JOB_KEY)
					VALUES (NEXT VALUE FOR BATCH_JOB_SEQ, 0, 'oldJob', 'key')
					""");
			// leave a gap, as a rolled back job instance creation does
			jdbc.queryForObject("VALUES NEXT VALUE FOR BATCH_JOB_SEQ", Long.class);

			new ResourceDatabasePopulator(new FileSystemResource(
					"src/main/resources/org/springframework/batch/core/migration/6.0/migration-h2.sql"))
				.execute(datasource);

			JdbcJobRepositoryFactoryBean factory = new JdbcJobRepositoryFactoryBean();
			factory.setDataSource(datasource);
			factory.setTransactionManager(new JdbcTransactionManager(datasource));
			factory.afterPropertiesSet();

			Assertions.assertEquals(3L, factory.getObject().createJobInstance("newJob", new JobParameters()).getId());
		}
		finally {
			datasource.shutdown();
		}
	}

}
