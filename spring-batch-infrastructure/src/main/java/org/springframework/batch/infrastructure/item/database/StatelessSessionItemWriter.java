/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.StatelessSession;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.jpa.hibernate.SpringSessionContext;
import org.springframework.util.Assert;

import java.util.List;

/**
 * {@link ItemWriter} that is using a Hibernate StatelessSession to persist any entities.
 * <p>
 * It is required that {@link #write(Chunk)} is called inside a transaction.<br>
 *
 * The reader must be configured with an {@link org.hibernate.SessionFactory} that is
 * capable of participating in Spring managed transactions.
 * <p>
 * The writer is thread-safe after its properties are set (normal singleton behaviour), so
 * it can be used to write in multiple concurrent transactions.
 *
 * @author Philippe Marschall
 * @since 6.1
 */
public class StatelessSessionItemWriter<T> implements ItemWriter<T> {

	/**
	 * Operation mode of the item writer.
	 */
	public enum Mode {

		/**
		 * Insert items into the database using
		 * {@link StatelessSession#insertMultiple(java.util.List)}.
		 */
		INSERT,
		/**
		 * Updates items in the database using
		 * {@link StatelessSession#updateMultiple(java.util.List)}.
		 */
		UPDATE,
		/**
		 * Upserts items in the database using
		 * {@link StatelessSession#upsertMultiple(java.util.List)}.
		 */
		UPSERT,
		/**
		 * Deletes items from the database using
		 * {@link StatelessSession#deleteMultiple(java.util.List)}.
		 */
		DELETE

	}

	protected static final Log logger = LogFactory.getLog(StatelessSessionItemWriter.class);

	private final SessionFactory sessionFactory;

	private Mode mode = Mode.INSERT;

	/**
	 * Create a new {@link StatelessSessionItemWriter} instance.
	 * @param sessionFactory the session factory to use
	 */
	public StatelessSessionItemWriter(SessionFactory sessionFactory) {
		Assert.notNull(sessionFactory, "SessionFactory must not be null");
		this.sessionFactory = sessionFactory;
	}

	/**
	 * Set the operating {@link Mode} to be applied by this writer. Defaults to
	 * {@link Mode#INSERT}.
	 * @param mode the mode to be used.
	 */
	public void setMode(Mode mode) {
		Assert.notNull(mode, "Mode must not be null");
		this.mode = mode;
	}

	/**
	 * Get the operating {@link Mode} of the item writer.
	 * @return the operating mode
	 */
	public Mode getMode() {
		return mode;
	}

	/**
	 * Insert all provided items.
	 *
	 * @see ItemWriter#write(Chunk)
	 */
	@Override
	public void write(Chunk<? extends T> chunk) {
		StatelessSession statelessSession;
		try {
			statelessSession = SpringSessionContext.currentStatelessSession(this.sessionFactory);
		}
		catch (HibernateException e) {
			throw new DataAccessResourceFailureException("Unable to obtain a transactional StatelessSession", e);
		}
		doWrite(statelessSession, chunk);
	}

	/**
	 * Do perform the actual write operation. This can be overridden in a subclass if
	 * necessary.
	 * @param statelessSession the StatelessSession to use for the operation
	 * @param chunk the chunk of items to use for the write operation
	 */
	protected void doWrite(StatelessSession statelessSession, Chunk<? extends T> chunk) {

		if (logger.isDebugEnabled()) {
			logger.debug("Writing to Hibernate with " + chunk.size() + " items.");
		}

		if (!chunk.isEmpty()) {
			List<? extends T> items = chunk.getItems();
			switch (this.mode) {
				case INSERT -> statelessSession.insertMultiple(items);
				case UPDATE -> statelessSession.updateMultiple(items);
				case UPSERT -> statelessSession.upsertMultiple(items);
				case DELETE -> statelessSession.deleteMultiple(items);
			}
		}

	}

}
