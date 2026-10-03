/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.hibernate.StatelessSession;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.SelectionQuery;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.sample.Foo;

/**
 * Test for {@link NativeSelectionQueryProvider}s.
 *
 * @author Philippe Marschall
 */
class NativeSelectionQueryProviderTests {

	@Test
	void testJpaNamedQueryProviderNamedQueryIsProvided() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new NativeSelectionQueryProvider<>("", Foo.class));
		assertEquals("sqlQuery must not be empty.", exception.getMessage());
	}

	@Test
	void testJpaNamedQueryProviderEntityClassIsProvided() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new NativeSelectionQueryProvider<>("select * from T_FOOS", null));
		assertEquals("resultType must not be null.", exception.getMessage());
	}

	@Test
	void testNamedQueryCreation() {
		// given
		String nativeQuery = "select * from T_FOOS";
		@SuppressWarnings("unchecked")
		NativeQuery<Foo> query = mock(NativeQuery.class);
		var statelessSession = mock(StatelessSession.class);
		when(statelessSession.createNativeQuery(nativeQuery, Foo.class)).thenReturn(query);
		var namedSelectionQueryProvider = new NativeSelectionQueryProvider<>(nativeQuery, Foo.class);

		// when
		SelectionQuery<Foo> result = namedSelectionQueryProvider.createSelectionQuery(statelessSession);

		// then
		assertNotNull(result);
		verify(statelessSession).createNativeQuery(nativeQuery, Foo.class);
	}

}
