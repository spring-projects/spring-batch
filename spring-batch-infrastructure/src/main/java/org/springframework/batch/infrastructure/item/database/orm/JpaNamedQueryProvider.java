/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database.orm;

import jakarta.persistence.Query;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * This query provider creates JPA named {@link Query}s.
 *
 * @author Mahmoud Ben Hassine
 * @author Parikshit Dutta
 * @author Stefano Cordio
 * @since 4.3
 * @param <E> entity returned by executing the query
 */
public class JpaNamedQueryProvider<E> extends AbstractJpaQueryProvider {

	private @Nullable Class<E> entityClass;

	private @Nullable String namedQuery;

	@SuppressWarnings("DataFlowIssue")
	@Override
	public Query createQuery() {
		return getEntityManager().createNamedQuery(this.namedQuery, this.entityClass);
	}

	/**
	 * @param namedQuery name of a jpa named query
	 */
	public void setNamedQuery(String namedQuery) {
		this.namedQuery = namedQuery;
	}

	/**
	 * @param entityClazz name of a jpa entity class
	 */
	public void setEntityClass(Class<E> entityClazz) {
		this.entityClass = entityClazz;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.state(StringUtils.hasText(this.namedQuery), "Named query cannot be empty");
		Assert.state(this.entityClass != null, "Entity class cannot be NULL");
	}

}
