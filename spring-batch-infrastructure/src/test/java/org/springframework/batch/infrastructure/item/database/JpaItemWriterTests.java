/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Thomas Risberg
 * @author Will Schipp
 * @author Chris Cranford
 * @author Mahmoud Ben Hassine
 */
class JpaItemWriterTests {

	EntityManagerFactory emf;

	JpaItemWriter<Object> writer;

	@BeforeEach
	void setUp() {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}
		emf = mock();
		writer = new JpaItemWriter<>(emf);
	}

	@Test
	void testWriteAndFlushSunnyDay() {
		EntityManager em = mock();
		em.contains("foo");
		em.contains("bar");
		em.merge("bar");
		em.flush();
		TransactionSynchronizationManager.bindResource(emf, new EntityManagerHolder(em));

		Chunk<String> items = Chunk.of("foo", "bar");

		writer.write(items);

		TransactionSynchronizationManager.unbindResource(emf);
	}

	@Test
	void testPersist() {
		writer.setUsePersist(true);
		EntityManager em = mock();
		TransactionSynchronizationManager.bindResource(emf, new EntityManagerHolder(em));
		Chunk<String> chunk = Chunk.of("persist1", "persist2");
		writer.write(chunk);
		verify(em).persist(chunk.getItems().get(0));
		verify(em).persist(chunk.getItems().get(1));
		TransactionSynchronizationManager.unbindResource(emf);
	}

	@Test
	void testWriteAndFlushWithFailure() {
		final RuntimeException ex = new RuntimeException("ERROR");
		EntityManager em = mock();
		em.contains("foo");
		em.contains("bar");
		em.merge("bar");
		when(em).thenThrow(ex);
		TransactionSynchronizationManager.bindResource(emf, new EntityManagerHolder(em));

		Exception exception = assertThrows(RuntimeException.class, () -> writer.write(Chunk.of("foo", "bar")));
		assertEquals("ERROR", exception.getMessage());

		TransactionSynchronizationManager.unbindResource(emf);
	}

}
