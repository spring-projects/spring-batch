/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ExecutionContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaPagingItemReaderTests {

	private EntityManagerFactory entityManagerFactory;

	private JpaPagingItemReader<Object> reader;

	@BeforeEach
	void setUp() {
		entityManagerFactory = mock();
		reader = new JpaPagingItemReader<>(entityManagerFactory);
		reader.setQueryString("select o from Object o");
	}

	@Test
	void closeShouldNotThrowWhenReaderWasNeverOpened() throws Exception {
		reader.afterPropertiesSet();

		assertDoesNotThrow(reader::close);
	}

	@Test
	void closeShouldCloseEntityManagerWhenReaderWasOpened() throws Exception {
		EntityManager entityManager = mock();
		when(entityManagerFactory.createEntityManager(anyMap())).thenReturn(entityManager);
		reader.afterPropertiesSet();

		reader.open(new ExecutionContext());
		reader.close();

		verify(entityManager).close();
	}

}
