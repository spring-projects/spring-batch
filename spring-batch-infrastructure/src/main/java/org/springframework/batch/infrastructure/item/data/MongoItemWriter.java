/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.data;

import static java.util.stream.Collectors.toList;

import java.util.List;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.data.mongodb.MongoDatabaseUtils;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.BulkOperations.BulkMode;
import org.springframework.data.mongodb.core.FindAndReplaceOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

/**
 * <p>
 * A {@link ItemWriter} implementation that writes to a MongoDB store using an
 * implementation of Spring Data's {@link MongoOperations}, with bulk operations (insert,
 * upsert or remove, depending on the {@link Mode}).
 * </p>
 *
 * <p>
 * When a MongoDB transaction is active (with a {@code MongoTransactionManager}, which
 * requires MongoDB 4.0 or later on a replica set, or 4.2 or later on a sharded cluster),
 * the items are written immediately, as part of the transaction, and the writes are
 * rolled back with it. Write errors are thrown by {@link #write(Chunk)}, so the skip
 * policy of a fault-tolerant step applies to them. Note that a write error aborts the
 * MongoDB transaction, so it cannot be retried in the same transaction: declare such
 * errors as skippable rather than retryable, so that the items are re-attempted in new
 * transactions. This requires the template to be a {@link MongoTemplate}, through which
 * the MongoDB transaction is detected.
 * </p>
 *
 * <p>
 * When another kind of transaction is active (like with the default
 * {@code ResourcelessTransactionManager} of steps), the items are buffered and written
 * just before the transaction commits. The writes are not transactional: they are
 * performed as late as possible, but they are not rolled back if an error occurs. Since
 * the items are written when the transaction commits, write errors are thrown outside the
 * call to {@link #write(Chunk)}, so the skip and retry policies of a fault-tolerant step
 * do not apply to them.
 * </p>
 *
 * <p>
 * This writer is thread-safe once all properties are set (normal singleton behavior) so
 * it can be used in multiple concurrent transactions.
 * </p>
 *
 * @author Michael Minella
 * @author Parikshit Dutta
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 *
 */
public class MongoItemWriter<T> implements ItemWriter<T> {

	/**
	 * Operation mode of the item writer.
	 *
	 * @since 5.1
	 */
	public enum Mode {

		/**
		 * Insert items into the target collection using
		 * {@link BulkOperations#insert(Object)}.
		 */
		INSERT,
		/**
		 * Insert or update items into the target collection using
		 * {@link BulkOperations#replaceOne(Query, Object, FindAndReplaceOptions)}.
		 */
		UPSERT,
		/**
		 * Remove items from the target collection using
		 * {@link BulkOperations#remove(Query)}.
		 */
		REMOVE;

	}

	private static final String ID_KEY = "_id";

	private MongoOperations template;

	private final Object bufferKey;

	private @Nullable String collection;

	private Mode mode = Mode.UPSERT;

	private List<String> primaryKeys = List.of(ID_KEY);

	/**
	 * Create a new instance of {@link MongoItemWriter} with the provided
	 * {@link MongoOperations} template. The template is required.
	 * @param template the template implementation to be used. Must not be null.
	 * @since 6.0
	 */
	public MongoItemWriter(MongoOperations template) {
		Assert.notNull(template, "MongoOperations must not be null");
		this.template = template;
		this.bufferKey = new Object();
	}

	/**
	 * Set the operating {@link Mode} to be applied by this writer. Defaults to
	 * {@link Mode#UPSERT}.
	 * @param mode the mode to be used.
	 * @since 5.1
	 */
	public void setMode(Mode mode) {
		this.mode = mode;
	}

	/**
	 * Get the operating {@link Mode} of the item writer.
	 * @return the operating mode
	 * @since 5.1
	 */
	public Mode getMode() {
		return mode;
	}

	/**
	 * Set the {@link MongoOperations} to be used to save items to be written.
	 * @param template the template implementation to be used.
	 * @deprecated since 6.1 in favor of passing the template to the constructor.
	 * Scheduled for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	public void setTemplate(MongoOperations template) {
		this.template = template;
	}

	/**
	 * Get the {@link MongoOperations} to be used to save items to be written. This can be
	 * called by a subclass if necessary.
	 * @return template the template implementation to be used.
	 */
	protected MongoOperations getTemplate() {
		return template;
	}

	/**
	 * Set the name of the Mongo collection to be written to.
	 * @param collection the name of the collection.
	 */
	public void setCollection(@Nullable String collection) {
		this.collection = collection;
	}

	/**
	 * Get the Mongo collection name.
	 * @return the collection name
	 * @since 5.1
	 */
	public @Nullable String getCollection() {
		return collection;
	}

	/**
	 * Set the primary keys to associate with the document being written. These fields
	 * should uniquely identify a single object.
	 * @param primaryKeys The primary keys to use.
	 * @since 5.2.3
	 */
	public void setPrimaryKeys(List<String> primaryKeys) {
		Assert.notEmpty(primaryKeys, "The primaryKeys list must have one or more keys.");

		this.primaryKeys = primaryKeys;
	}

	/**
	 * Get the list of primary keys associated with the document being written.
	 * @return the list of primary keys
	 * @since 5.2.3
	 */
	public List<String> getPrimaryKeys() {
		return primaryKeys;
	}

	/**
	 * If a MongoDB transaction is active, or if no transaction is active, write items
	 * immediately using the provided template. If another kind of transaction is active,
	 * buffer items to be written just before commit.
	 *
	 * @see ItemWriter#write(Chunk)
	 */
	@SuppressWarnings(value = { "unchecked", "rawtypes" })
	@Override
	public void write(Chunk<? extends T> chunk) throws Exception {
		if (!transactionActive() || mongoTransactionActive()) {
			doWrite(chunk);
			return;
		}

		Chunk bufferedItems = getCurrentBuffer();
		if (bufferedItems != null) {
			bufferedItems.addAll(chunk.getItems());
		}
	}

	/**
	 * Performs the actual write to the store via the template. This can be overridden by
	 * a subclass if necessary.
	 * @param chunk the chunk of items to be persisted.
	 */
	protected void doWrite(Chunk<? extends T> chunk) {
		if (!chunk.isEmpty()) {
			switch (this.mode) {
				case INSERT -> insert(chunk);
				case REMOVE -> remove(chunk);
				default -> upsert(chunk);
			}
		}
	}

	private void insert(Chunk<? extends T> chunk) {
		BulkOperations bulkOperations = initBulkOperations(chunk.getItems().get(0));
		@SuppressWarnings("DataFlowIssue")
		MongoConverter mongoConverter = this.template.getConverter();
		for (Object item : chunk) {
			Document document = new Document();
			mongoConverter.write(item, document);
			bulkOperations.insert(document);
		}
		bulkOperations.execute();
	}

	private void remove(Chunk<? extends T> chunk) {
		BulkOperations bulkOperations = initBulkOperations(chunk.getItems().get(0));
		@SuppressWarnings("DataFlowIssue")
		MongoConverter mongoConverter = this.template.getConverter();
		for (Object item : chunk) {
			Document document = new Document();
			mongoConverter.write(item, document);

			List<Criteria> criteriaList = primaryKeys.stream()
				.filter(document::containsKey)
				.map(key -> Criteria.where(key).is(document.get(key)))
				.collect(toList());
			if (!criteriaList.isEmpty()) {
				Query query = new Query();
				criteriaList.forEach(query::addCriteria);
				bulkOperations.remove(query);
			}
		}
		bulkOperations.execute();
	}

	private void upsert(Chunk<? extends T> chunk) {
		BulkOperations bulkOperations = initBulkOperations(chunk.getItems().get(0));
		@SuppressWarnings("DataFlowIssue")
		MongoConverter mongoConverter = this.template.getConverter();
		FindAndReplaceOptions upsert = new FindAndReplaceOptions().upsert();
		for (Object item : chunk) {
			Document document = new Document();
			mongoConverter.write(item, document);

			Query query = new Query();
			List<Criteria> criteriaList = primaryKeys.stream()
				.filter(document::containsKey)
				.map(key -> Criteria.where(key).is(document.get(key)))
				.collect(toList());

			if (criteriaList.isEmpty()) {
				Object objectId = document.get(ID_KEY) != null ? document.get(ID_KEY) : new ObjectId();
				query.addCriteria(Criteria.where(ID_KEY).is(objectId));
			}
			else {
				criteriaList.forEach(query::addCriteria);
			}

			bulkOperations.replaceOne(query, document, upsert);
		}
		bulkOperations.execute();
	}

	@SuppressWarnings("DataFlowIssue")
	private BulkOperations initBulkOperations(Object item) {
		return StringUtils.hasText(this.collection) //
				? this.template.bulkOps(BulkMode.ORDERED, this.collection)
				: this.template.bulkOps(BulkMode.ORDERED, ClassUtils.getUserClass(item));
	}

	private boolean transactionActive() {
		return TransactionSynchronizationManager.isActualTransactionActive();
	}

	private boolean mongoTransactionActive() {
		return this.template instanceof MongoTemplate mongoTemplate
				&& MongoDatabaseUtils.isTransactionActive(mongoTemplate.getMongoDatabaseFactory());
	}

	@SuppressWarnings("unchecked")
	private @Nullable Chunk<T> getCurrentBuffer() {
		if (!TransactionSynchronizationManager.hasResource(bufferKey)) {
			TransactionSynchronizationManager.bindResource(bufferKey, new Chunk<T>());

			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void beforeCommit(boolean readOnly) {
					Chunk<T> chunk = (Chunk<T>) TransactionSynchronizationManager.getResource(bufferKey);

					if (chunk != null && !chunk.isEmpty()) {
						if (!readOnly) {
							doWrite(chunk);
						}
					}
				}

				@Override
				public void afterCompletion(int status) {
					if (TransactionSynchronizationManager.hasResource(bufferKey)) {
						TransactionSynchronizationManager.unbindResource(bufferKey);
					}
				}
			});
		}

		return (Chunk<T>) TransactionSynchronizationManager.getResource(bufferKey);
	}

}
