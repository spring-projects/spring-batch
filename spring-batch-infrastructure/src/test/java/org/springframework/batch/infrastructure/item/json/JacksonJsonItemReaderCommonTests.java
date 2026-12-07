/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.json;

import org.springframework.batch.infrastructure.item.sample.Foo;

/**
 * @author Mahmoud Ben Hassine
 */
class JacksonJsonItemReaderCommonTests extends JsonItemReaderCommonTests {

	@Override
	protected JsonObjectReader<Foo> getJsonObjectReader() {
		return new JacksonJsonObjectReader<>(Foo.class);
	}

}
