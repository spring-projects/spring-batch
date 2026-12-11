/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import org.hibernate.StatelessSession;
import org.hibernate.query.SelectionQuery;
import org.springframework.util.Assert;

/**
 * This query provider creates Hibernate named {@link SelectionQuery}s.
 *
 * @author Philippe Marschall
 * @param <T> the result type
 * @since 6.1
 */
public class NamedSelectionQueryProvider<T> extends AbstractSelectionQueryProvider<T> {

	private final String name;

	public NamedSelectionQueryProvider(String name, Class<T> resultType) {
		super(resultType);
		Assert.hasLength(name, "query name is required.");
		this.name = name;
	}

	@Override
	public SelectionQuery<T> createSelectionQuery(StatelessSession statelessSession) {
		return statelessSession.createNamedSelectionQuery(this.name, this.getResultType());
	}

}
