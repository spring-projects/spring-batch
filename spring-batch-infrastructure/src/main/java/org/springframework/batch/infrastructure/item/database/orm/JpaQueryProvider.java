/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.database.orm;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Interface defining the functionality to be provided for generating queries for use with
 * JPA {@link ItemReader}s or other custom-built artifacts.
 *
 * @author Anatoly Polinsky
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 */
public interface JpaQueryProvider {

	/**
	 * Create the query object.
	 * @return created query
	 */
	Query createQuery();

	/**
	 * Provide an {@link EntityManager} for the query to be built.
	 * @param entityManager to be used by the {@link JpaQueryProvider}.
	 */
	void setEntityManager(EntityManager entityManager);

}
