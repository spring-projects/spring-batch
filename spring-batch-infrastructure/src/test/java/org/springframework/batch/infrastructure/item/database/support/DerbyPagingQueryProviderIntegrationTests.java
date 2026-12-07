/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.support;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * @author Henning Pöttker
 */
@SpringJUnitConfig
class DerbyPagingQueryProviderIntegrationTests extends AbstractPagingQueryProviderIntegrationTests {

	DerbyPagingQueryProviderIntegrationTests(@Autowired DataSource dataSource) {
		super(dataSource, new DerbyPagingQueryProvider());
	}

	@Configuration
	static class TestConfiguration {

		@Bean
		public DataSource dataSource() throws Exception {
			return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.DERBY)
				.addScript("/org/springframework/batch/infrastructure/item/database/support/query-provider-fixture.sql")
				.generateUniqueName(true)
				.build();
		}

	}

}
