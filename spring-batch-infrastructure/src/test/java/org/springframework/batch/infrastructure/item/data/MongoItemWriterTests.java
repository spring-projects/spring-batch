/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.data;

import java.util.ArrayList;
import java.util.List;

import com.mongodb.client.ClientSession;
import com.mongodb.session.ServerSession;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.data.MongoItemWriter;
import org.springframework.batch.infrastructure.item.data.MongoItemWriter.Mode;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Michael Minella
 * @author Parikshit Dutta
 * @author Mahmoud Ben Hassine
 */
@MockitoSettings(strictness = Strictness.LENIENT)
class MongoItemWriterTests {

	private MongoItemWriter<Object> writer;

	@Mock
	private MongoOperations template;

	@Mock
	private BulkOperations bulkOperations;

	@Mock
	DbRefResolver dbRefResolver;

	private final PlatformTransactionManager transactionManager = new ResourcelessTransactionManager();

	@BeforeEach
	void setUp() throws Exception {
		when(this.template.bulkOps(any(), anyString())).thenReturn(this.bulkOperations);
		when(this.template.bulkOps(any(), any(Class.class))).thenReturn(this.bulkOperations);

		MappingContext<MongoPersistentEntity<?>, MongoPersistentProperty> mappingContext = new MongoMappingContext();
		MappingMongoConverter mongoConverter = spy(new MappingMongoConverter(this.dbRefResolver, mappingContext));
		when(this.template.getConverter()).thenReturn(mongoConverter);

		writer = new MongoItemWriter<>(template);
	}

	@Test
	void testWriteNoTransactionNoCollection() throws Exception {
		Chunk<Item> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).replaceOne(any(Query.class), any(Object.class), any());
	}

	@Test
	void testWriteNoTransactionWithCollection() throws Exception {
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");

		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).replaceOne(any(Query.class), any(Object.class), any());
	}

	@Test
	void testWriteNoTransactionNoItems() throws Exception {
		writer.write(new Chunk<>());

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	@Test
	void testWriteTransactionNoCollection() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).replaceOne(any(Query.class), any(Object.class), any());
	}

	@Test
	void testWriteTransactionWithCollection() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).replaceOne(any(Query.class), any(Object.class), any());
	}

	@Test
	void testWriteTransactionFails() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");

		Exception exception = assertThrows(RuntimeException.class,
				() -> new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
					assertDoesNotThrow(() -> writer.write(items));
					throw new RuntimeException("force rollback");
				}));
		assertEquals(exception.getMessage(), "force rollback");

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	/**
	 * A pointless use case but validates that the flag is still honored.
	 *
	 */
	@Test
	void testWriteTransactionReadOnly() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");

		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setReadOnly(true);
		transactionTemplate.execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	@Test
	void testRemoveNoObjectIdNoCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, never()).remove(any(Query.class));
	}

	@Test
	void testRemoveNoObjectIdWithCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");
		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, never()).remove(any(Query.class));
	}

	@Test
	void testRemoveNoTransactionNoCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item(1), new Item(2));

		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).remove(any(Query.class));
	}

	@Test
	void testRemoveNoTransactionWithCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item(1), new Item(2));

		writer.setCollection("collection");

		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).remove(any(Query.class));
	}

	// BATCH-2018, test code updated to pass BATCH-3713
	@Test
	void testResourceKeyCollision() {
		final int limit = 5000;
		List<MongoItemWriter<String>> writers = new ArrayList<>(limit);
		final String[] documents = new String[limit];
		final String[] results = new String[limit];
		for (int i = 0; i < limit; i++) {
			final int index = i;
			MongoOperations mongoOperations = mock();
			BulkOperations bulkOperations = mock();
			MongoConverter mongoConverter = mock();

			when(mongoOperations.bulkOps(any(), any(Class.class))).thenReturn(bulkOperations);
			when(mongoOperations.getConverter()).thenReturn(mongoConverter);

			// mocking the object to document conversion which is used in forming bulk
			// operation
			doAnswer(invocation -> {
				documents[index] = (String) invocation.getArguments()[0];
				return null;
			}).when(mongoConverter).write(any(String.class), any(Document.class));

			doAnswer(invocation -> {
				if (results[index] == null) {
					results[index] = documents[index];
				}
				else {
					results[index] += documents[index];
				}
				return null;
			}).when(bulkOperations).replaceOne(any(Query.class), any(Document.class), any());

			writers.add(i, new MongoItemWriter<>(mongoOperations));
			writers.get(i).setTemplate(mongoOperations);
		}

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				for (int i = 0; i < limit; i++) {
					writers.get(i).write(Chunk.of(String.valueOf(i)));
				}
			}
			catch (Exception e) {
				throw new IllegalStateException("Unexpected Exception", e);
			}
			return null;
		});

		for (int i = 0; i < limit; i++) {
			assertEquals(String.valueOf(i), results[i]);
		}
	}

	// BATCH-4149

	@Test
	void testInsertModeNoTransactionNoCollection() throws Exception {
		Chunk<Item> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);
		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).insert(any(Object.class));
	}

	@Test
	void testInsertModeNoTransactionWithCollection() throws Exception {
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);
		writer.setCollection("collection");

		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).insert(any(Object.class));
	}

	@Test
	void testInsertModeNoTransactionNoItems() throws Exception {
		writer.setMode(Mode.INSERT);
		writer.write(new Chunk<>());

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	@Test
	void testInsertModeTransactionNoCollection() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).insert(any(Object.class));
	}

	@Test
	void testInsertModeTransactionWithCollection() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);
		writer.setCollection("collection");

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).insert(any(Object.class));
	}

	@Test
	void testInsertModeTransactionFails() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);
		writer.setCollection("collection");

		Exception exception = assertThrows(RuntimeException.class,
				() -> new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
					assertDoesNotThrow(() -> writer.write(items));
					throw new RuntimeException("force rollback");
				}));
		assertEquals(exception.getMessage(), "force rollback");

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	@Test
	void testInsertModeTransactionReadOnly() {
		final Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setMode(Mode.INSERT);
		writer.setCollection("collection");

		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setReadOnly(true);
		transactionTemplate.execute((TransactionCallback<Void>) status -> {
			assertDoesNotThrow(() -> writer.write(items));
			return null;
		});

		verifyNoInteractions(template);
		verifyNoInteractions(bulkOperations);
	}

	@Test
	void testRemoveModeNoObjectIdNoCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, never()).remove(any(Query.class));
	}

	@Test
	void testRemoveModeNoObjectIdWithCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		writer.setCollection("collection");
		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, never()).remove(any(Query.class));
	}

	@Test
	void testRemoveModeNoTransactionNoCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item(1), new Item(2));

		writer.write(items);

		verify(template).bulkOps(any(), any(Class.class));
		verify(bulkOperations, times(2)).remove(any(Query.class));
	}

	@Test
	void testRemoveModeNoTransactionWithCollection() throws Exception {
		writer.setMode(Mode.REMOVE);
		Chunk<Object> items = Chunk.of(new Item(1), new Item(2));

		writer.setCollection("collection");

		writer.write(items);

		verify(template).bulkOps(any(), eq("collection"));
		verify(bulkOperations, times(2)).remove(any(Query.class));
	}

	@Test
	void testWriteInMongoTransactionWritesImmediately() {
		MongoDatabaseFactory databaseFactory = mongoDatabaseFactoryWithActiveTransaction();
		MongoItemWriter<Object> writer = new MongoItemWriter<>(mongoTemplate(databaseFactory));
		writer.setCollection("collection");
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		new TransactionTemplate(new MongoTransactionManager(databaseFactory))
			.execute((TransactionCallback<Void>) status -> {
				assertDoesNotThrow(() -> writer.write(items));
				// written in the transaction, before the commit
				verify(bulkOperations).execute();
				return null;
			});

		verify(bulkOperations, times(1)).execute();
	}

	@Test
	void testWriteInMongoTransactionFailureIsThrownByWriter() {
		MongoDatabaseFactory databaseFactory = mongoDatabaseFactoryWithActiveTransaction();
		MongoItemWriter<Object> writer = new MongoItemWriter<>(mongoTemplate(databaseFactory));
		writer.setCollection("collection");
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));
		when(bulkOperations.execute()).thenThrow(new RuntimeException("write failed"));

		new TransactionTemplate(new MongoTransactionManager(databaseFactory))
			.execute((TransactionCallback<Void>) status -> {
				Exception exception = assertThrows(RuntimeException.class, () -> writer.write(items));
				assertEquals("write failed", exception.getMessage());
				status.setRollbackOnly();
				return null;
			});
	}

	@Test
	void testWriteInMongoTransactionWithoutMongoTemplateIsBuffered() {
		MongoDatabaseFactory databaseFactory = mongoDatabaseFactoryWithActiveTransaction();
		writer.setCollection("collection");
		Chunk<Object> items = Chunk.of(new Item("Foo"), new Item("Bar"));

		new TransactionTemplate(new MongoTransactionManager(databaseFactory))
			.execute((TransactionCallback<Void>) status -> {
				assertDoesNotThrow(() -> writer.write(items));
				// the transaction cannot be detected without a MongoTemplate
				verifyNoInteractions(bulkOperations);
				return null;
			});

		verify(bulkOperations).execute();
	}

	private MongoDatabaseFactory mongoDatabaseFactoryWithActiveTransaction() {
		ClientSession session = mock(ClientSession.class);
		when(session.getServerSession()).thenReturn(mock(ServerSession.class));
		when(session.hasActiveTransaction()).thenReturn(true);
		MongoDatabaseFactory databaseFactory = mock(MongoDatabaseFactory.class);
		when(databaseFactory.getSession(any())).thenReturn(session);
		return databaseFactory;
	}

	private MongoTemplate mongoTemplate(MongoDatabaseFactory databaseFactory) {
		MongoTemplate mongoTemplate = mock(MongoTemplate.class);
		when(mongoTemplate.getMongoDatabaseFactory()).thenReturn(databaseFactory);
		when(mongoTemplate.bulkOps(any(), anyString())).thenReturn(this.bulkOperations);
		MongoConverter converter = this.template.getConverter();
		when(mongoTemplate.getConverter()).thenReturn(converter);
		return mongoTemplate;
	}

	static class Item {

		Integer id;

		String name;

		public Item(Integer id) {
			this.id = id;
		}

		public Item(String name) {
			this.name = name;
		}

	}

}