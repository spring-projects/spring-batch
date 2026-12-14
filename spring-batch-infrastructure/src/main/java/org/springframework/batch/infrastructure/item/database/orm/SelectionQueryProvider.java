/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import org.hibernate.StatelessSession;
import org.hibernate.query.SelectionQuery;
import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Interface defining the functionality to be provided for generating queries for use with
 * Hibernate StatelessSession {@link ItemReader}s or other custom-built artifacts.
 *
 * Implementations are thread-safe, so it can be used to write in multiple concurrent
 * readers.
 *
 * @author Philippe Marschall
 * @since 6.1
 */
public interface SelectionQueryProvider<T> {

	/**
	 * Create the selection query object.
	 * @param statelessSession to be used by the {@link SelectionQueryProvider}.
	 * @return created query
	 */
	SelectionQuery<T> createSelectionQuery(StatelessSession statelessSession);

}
