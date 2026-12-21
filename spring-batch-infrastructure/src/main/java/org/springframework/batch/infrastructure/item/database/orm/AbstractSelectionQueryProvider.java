/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import org.hibernate.query.SelectionQuery;
import org.springframework.util.Assert;

/**
 * Abstract Selection Query Provider to serve as a base class for all Hibernate
 * {@link SelectionQuery} providers.
 *
 * @author Philippe Marschall
 * @param <T> the result type
 * @since 6.1
 */
public abstract class AbstractSelectionQueryProvider<T> implements SelectionQueryProvider<T> {

	private final Class<T> resultType;

	public AbstractSelectionQueryProvider(Class<T> resultType) {
		Assert.notNull(resultType, "resultType must not be null.");
		this.resultType = resultType;
	}

	protected Class<T> getResultType() {
		return resultType;
	}

}
