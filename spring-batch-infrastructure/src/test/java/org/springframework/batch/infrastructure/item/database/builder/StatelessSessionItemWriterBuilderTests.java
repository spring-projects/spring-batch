/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.builder;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.SharedStatelessSessionBuilder;
import org.hibernate.StatelessSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.database.StatelessSessionItemWriter;
import org.springframework.batch.infrastructure.item.database.StatelessSessionItemWriter.Mode;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.orm.jpa.hibernate.SessionHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * @author Philippe Marschall
 */
@ExtendWith(MockitoExtension.class)
class StatelessSessionItemWriterBuilderTests {

	@Mock
	private SessionFactory sessionFactory;

	@Mock
	private Session session;

	@Mock
	private StatelessSession statelessSession;

	@BeforeEach
	void setUp() {
		TransactionSynchronizationManager.bindResource(this.sessionFactory, new SessionHolder(this.session));
	}

	@AfterEach
	void tearDown() {
		TransactionSynchronizationManager.unbindResource(this.sessionFactory);
	}

	@Test
	void testInsertMultiple() {
		StatelessSessionItemWriter<String> itemWriter = new StatelessSessionItemWriterBuilder<String>()
			.sessionFactory(this.sessionFactory)
			.build();

		Chunk<String> chunk = Chunk.of("foo", "bar");
		mockStatelessSessionAccess();

		doInTransaction(() -> itemWriter.write(chunk));

		verify(this.statelessSession).insertMultiple(chunk.getItems());
	}

	@Test
	void testUpdateMultiple() {
		StatelessSessionItemWriter<String> itemWriter = new StatelessSessionItemWriterBuilder<String>()
			.sessionFactory(this.sessionFactory)
			.mode(Mode.UPDATE)
			.build();

		Chunk<String> chunk = Chunk.of("foo", "bar");
		mockStatelessSessionAccess();

		doInTransaction(() -> itemWriter.write(chunk));

		verify(this.statelessSession).updateMultiple(chunk.getItems());
	}

	@Test
	void testUpsertMultiple() {
		StatelessSessionItemWriter<String> itemWriter = new StatelessSessionItemWriterBuilder<String>()
			.sessionFactory(this.sessionFactory)
			.mode(Mode.UPSERT)
			.build();

		Chunk<String> chunk = Chunk.of("foo", "bar");
		mockStatelessSessionAccess();

		doInTransaction(() -> itemWriter.write(chunk));

		verify(this.statelessSession).upsertMultiple(chunk.getItems());
	}

	@Test
	void testDeleteMultiple() {
		StatelessSessionItemWriter<String> itemWriter = new StatelessSessionItemWriterBuilder<String>()
			.sessionFactory(this.sessionFactory)
			.mode(Mode.DELETE)
			.build();

		Chunk<String> chunk = Chunk.of("foo", "bar");
		mockStatelessSessionAccess();

		doInTransaction(() -> itemWriter.write(chunk));

		verify(this.statelessSession).deleteMultiple(chunk.getItems());
	}

	private void doInTransaction(Runnable action) {
		PlatformTransactionManager transactionManager = new ResourcelessTransactionManager();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.executeWithoutResult(status -> action.run());
	}

	private void mockStatelessSessionAccess() {
		// statelessWithOptions().connection().open()
		SharedStatelessSessionBuilder statelessSessionBuilder = mock(SharedStatelessSessionBuilder.class);
		when(statelessSessionBuilder.connection()).thenReturn(statelessSessionBuilder);
		when(session.statelessWithOptions()).thenReturn(statelessSessionBuilder);
		when(statelessSessionBuilder.open()).thenReturn(this.statelessSession);
	}

	@Test
	void testValidation() {
		Exception exception = assertThrows(IllegalStateException.class,
				() -> new StatelessSessionItemWriterBuilder<String>().build());
		assertEquals("SessionFactory must be provided", exception.getMessage());
	}

}
