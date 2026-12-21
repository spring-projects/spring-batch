/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import org.hibernate.StatelessSession;
import org.hibernate.query.SelectionQuery;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.sample.Foo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test for {@link NamedSelectionQueryProvider}s.
 *
 * @author Philippe Marschall
 */
class NamedSelectionQueryProviderTests {

	@Test
	void testJpaNamedQueryProviderNamedQueryIsProvided() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new NamedSelectionQueryProvider<>("", Foo.class));
		assertEquals("query name is required.", exception.getMessage());
	}

	@Test
	void testJpaNamedQueryProviderEntityClassIsProvided() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new NamedSelectionQueryProvider<>("allFoos", null));
		assertEquals("resultType must not be null.", exception.getMessage());
	}

	@Test
	void testNamedQueryCreation() {
		// given
		String namedQuery = "allFoos";
		@SuppressWarnings("unchecked")
		SelectionQuery<Foo> query = mock(SelectionQuery.class);
		var statelessSession = mock(StatelessSession.class);
		when(statelessSession.createNamedSelectionQuery(namedQuery, Foo.class)).thenReturn(query);
		var namedSelectionQueryProvider = new NamedSelectionQueryProvider<>(namedQuery, Foo.class);

		// when
		SelectionQuery<Foo> result = namedSelectionQueryProvider.createSelectionQuery(statelessSession);

		// then
		assertNotNull(result);
		verify(statelessSession).createNamedSelectionQuery(namedQuery, Foo.class);
	}

}
