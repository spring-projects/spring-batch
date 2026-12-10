/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.database;

import org.springframework.batch.infrastructure.item.sample.Foo;

/**
 * @author Lucas Ward
 * @author Yanming Zhou
 *
 */
public interface FooDao {

	Foo getFoo(Object key);

}
