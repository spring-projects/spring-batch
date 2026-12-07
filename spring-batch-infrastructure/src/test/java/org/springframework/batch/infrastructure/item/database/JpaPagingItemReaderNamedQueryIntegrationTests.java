/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import jakarta.persistence.EntityManagerFactory;

import org.springframework.batch.infrastructure.item.database.orm.JpaNamedQueryProvider;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Integration Test for {@link JpaPagingItemReader} and {@link JpaNamedQueryProvider}.
 *
 * @author Parikshit Dutta
 * @author Mahmoud Ben Hassine
 */
@SpringJUnitConfig(locations = { "JpaPagingItemReaderCommonTests-context.xml" })
public class JpaPagingItemReaderNamedQueryIntegrationTests extends AbstractPagingItemReaderParameterTests {

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Override
	protected AbstractPagingItemReader<Foo> getItemReader() throws Exception {

		String namedQuery = "foosStartingFrom2";

		JpaPagingItemReader<Foo> reader = new JpaPagingItemReader<>(entityManagerFactory);

		// creating a named query provider as it would be created in configuration
		JpaNamedQueryProvider<Foo> jpaNamedQueryProvider = new JpaNamedQueryProvider<>();
		jpaNamedQueryProvider.setNamedQuery(namedQuery);
		jpaNamedQueryProvider.setEntityClass(Foo.class);
		jpaNamedQueryProvider.afterPropertiesSet();

		reader.setEntityManagerFactory(entityManagerFactory);
		reader.setQueryProvider(jpaNamedQueryProvider);
		reader.afterPropertiesSet();
		reader.setSaveState(true);

		return reader;
	}

}
