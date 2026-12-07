/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.springframework.jdbc.core.namedparam.SqlParameterSource;

/**
 * A convenient strategy for providing SqlParameterSource for named parameter SQL updates.
 *
 * @author Thomas Risberg
 * @since 2.0
 */
public interface ItemSqlParameterSourceProvider<T> {

	/**
	 * Provide parameter values in an {@link SqlParameterSource} based on values from the
	 * provided item.
	 * @param item the item to use for parameter values
	 * @return parameters extracted from the item
	 */
	SqlParameterSource createSqlParameterSource(T item);

}
