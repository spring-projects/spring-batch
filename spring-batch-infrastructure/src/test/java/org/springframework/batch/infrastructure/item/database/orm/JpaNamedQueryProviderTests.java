/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.batch.infrastructure.item.sample.Foo;

/**
 * Test for {@link JpaNamedQueryProvider}s.
 *
 * @author Parikshit Dutta
 * @author Mahmoud Ben Hassine
 */
class JpaNamedQueryProviderTests {

	@Test
	void testJpaNamedQueryProviderNamedQueryIsProvided() {
		JpaNamedQueryProvider<Foo> jpaNamedQueryProvider = new JpaNamedQueryProvider<>();
		jpaNamedQueryProvider.setEntityClass(Foo.class);

		try {
			jpaNamedQueryProvider.afterPropertiesSet();
		}
		catch (Exception exception) {
			assertEquals("Named query cannot be empty", exception.getMessage());
		}
	}

	@Test
	void testJpaNamedQueryProviderEntityClassIsProvided() {
		JpaNamedQueryProvider<Foo> jpaNamedQueryProvider = new JpaNamedQueryProvider<>();
		jpaNamedQueryProvider.setNamedQuery("allFoos");

		try {
			jpaNamedQueryProvider.afterPropertiesSet();
		}
		catch (Exception exception) {
			assertEquals("Entity class cannot be NULL", exception.getMessage());
		}
	}

	@Test
	void testNamedQueryCreation() throws Exception {
		// given
		String namedQuery = "allFoos";
		TypedQuery<Foo> query = mock();
		EntityManager entityManager = Mockito.mock();
		when(entityManager.createNamedQuery(namedQuery, Foo.class)).thenReturn(query);
		JpaNamedQueryProvider<Foo> jpaNamedQueryProvider = new JpaNamedQueryProvider<>();
		jpaNamedQueryProvider.setEntityManager(entityManager);
		jpaNamedQueryProvider.setEntityClass(Foo.class);
		jpaNamedQueryProvider.setNamedQuery(namedQuery);
		jpaNamedQueryProvider.afterPropertiesSet();

		// when
		Query result = jpaNamedQueryProvider.createQuery();

		// then
		assertNotNull(result);
		verify(entityManager).createNamedQuery(namedQuery, Foo.class);
	}

}
