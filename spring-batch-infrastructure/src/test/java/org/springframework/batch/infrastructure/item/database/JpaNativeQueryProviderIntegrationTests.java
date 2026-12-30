/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.database.orm.JpaNativeQueryProvider;
import org.springframework.batch.infrastructure.item.sample.Foo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Anatoly Polinsky
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
@SpringJUnitConfig(locations = { "JpaPagingItemReaderCommonTests-context.xml" })
public class JpaNativeQueryProviderIntegrationTests {

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	private final JpaNativeQueryProvider<Foo> jpaQueryProvider;

	public JpaNativeQueryProviderIntegrationTests() {
		jpaQueryProvider = new JpaNativeQueryProvider<>();
		jpaQueryProvider.setEntityClass(Foo.class);
	}

	@Test
	@Transactional
	void shouldRetrieveAndMapAllFoos() throws Exception {

		String sqlQuery = "select * from T_FOOS";
		jpaQueryProvider.setSqlQuery(sqlQuery);
		jpaQueryProvider.afterPropertiesSet();
		jpaQueryProvider.setEntityManager(entityManagerFactory.createEntityManager());

		Query query = jpaQueryProvider.createQuery();

		List<Foo> expectedFoos = new ArrayList<>();

		expectedFoos.add(new Foo(1, "bar1", 1));
		expectedFoos.add(new Foo(2, "bar2", 2));
		expectedFoos.add(new Foo(3, "bar3", 3));
		expectedFoos.add(new Foo(4, "bar4", 4));
		expectedFoos.add(new Foo(5, "bar5", 5));

		@SuppressWarnings("unchecked")
		List<Foo> actualFoos = query.getResultList();

		assertEquals(expectedFoos, actualFoos);
	}

	@Test
	@Transactional
	void shouldExecuteParameterizedQuery() throws Exception {

		String sqlQuery = "select * from T_FOOS where value >= :limit";

		jpaQueryProvider.setSqlQuery(sqlQuery);
		jpaQueryProvider.afterPropertiesSet();
		jpaQueryProvider.setEntityManager(entityManagerFactory.createEntityManager());

		Query query = jpaQueryProvider.createQuery();
		query.setParameter("limit", 3);

		List<Foo> expectedFoos = new ArrayList<>();

		expectedFoos.add(new Foo(3, "bar3", 3));
		expectedFoos.add(new Foo(4, "bar4", 4));
		expectedFoos.add(new Foo(5, "bar5", 5));

		@SuppressWarnings("unchecked")
		List<Foo> actualFoos = query.getResultList();

		assertEquals(expectedFoos, actualFoos);
	}

}
