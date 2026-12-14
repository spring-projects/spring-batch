/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import org.hibernate.StatelessSession;
import org.hibernate.query.SelectionQuery;
import org.springframework.util.Assert;

/**
 * This query provider creates Hibernate {@link SelectionQuery queries} from injected
 * native SQL queries.
 * <p>
 * This is useful if there is a need to utilize database-specific features such as query
 * hints, the {@code CONNECT} keyword in Oracle, etc.
 *
 * @author Philippe Marschall
 * @param <T> the result type
 * @since 6.1
 */
public class NativeSelectionQueryProvider<T> extends AbstractSelectionQueryProvider<T> {

	private final String sqlQuery;

	public NativeSelectionQueryProvider(String sqlQuery, Class<T> resultType) {
		super(resultType);
		Assert.hasLength(sqlQuery, "sqlQuery must not be empty.");
		this.sqlQuery = sqlQuery;
	}

	@Override
	public SelectionQuery<T> createSelectionQuery(StatelessSession statelessSession) {
		// no createNativeSelectionQuery exists yet
		return statelessSession.createNativeQuery(this.sqlQuery, this.getResultType());
	}

}
