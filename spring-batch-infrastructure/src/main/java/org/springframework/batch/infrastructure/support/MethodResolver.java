/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.support;

import java.lang.reflect.Method;

import org.jspecify.annotations.Nullable;

/**
 * Strategy interface for detecting a single Method on a Class.
 *
 * @author Mark Fisher
 * @author Mahmoud Ben Hassine
 */
public interface MethodResolver {

	/**
	 * Find a single Method on the provided Object that matches this resolver's criteria.
	 * @param candidate the candidate Object whose Class should be searched for a Method
	 * @return a single Method or <code>null</code> if no Method matching this resolver's
	 * criteria can be found.
	 * @throws IllegalArgumentException if more than one Method defined on the given
	 * candidate's Class matches this resolver's criteria
	 */
	@Nullable Method findMethod(Object candidate) throws IllegalArgumentException;

	/**
	 * Find a <em>single</em> Method on the given Class that matches this resolver's
	 * criteria.
	 * @param clazz the Class instance on which to search for a Method
	 * @return a single Method or <code>null</code> if no Method matching this resolver's
	 * criteria can be found.
	 * @throws IllegalArgumentException if more than one Method defined on the given Class
	 * matches this resolver's criteria
	 */
	@Nullable Method findMethod(Class<?> clazz);

}
