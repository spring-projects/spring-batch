/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database.support;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.database.orm.JpaNativeQueryProvider;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.util.Assert;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Anatoly Polinsky
 * @author Dave Syer
 * @author Will Schipp
 * @author Mahmoud Ben Hassine
 */
class JpaNativeQueryProviderTests {

	private final JpaNativeQueryProvider<Foo> jpaQueryProvider;

	JpaNativeQueryProviderTests() {
		jpaQueryProvider = new JpaNativeQueryProvider<>();
		jpaQueryProvider.setEntityClass(Foo.class);
	}

	@Test
	void testCreateQuery() {

		String sqlQuery = "select * from T_FOOS where value >= :limit";
		jpaQueryProvider.setSqlQuery(sqlQuery);

		EntityManager entityManager = mock();
		Query query = mock();

		when(entityManager.createNativeQuery(sqlQuery, Foo.class)).thenReturn(query);

		jpaQueryProvider.setEntityManager(entityManager);
		Assert.notNull(jpaQueryProvider.createQuery(), "Query was null");
	}

}
