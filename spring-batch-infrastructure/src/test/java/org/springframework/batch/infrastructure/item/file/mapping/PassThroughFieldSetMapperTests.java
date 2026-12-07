/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.PassThroughFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSet;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dave Syer
 *
 */
class PassThroughFieldSetMapperTests {

	private final PassThroughFieldSetMapper mapper = new PassThroughFieldSetMapper();

	/**
	 * Test method for {@link PassThroughFieldSetMapper#mapFieldSet(FieldSet)}.
	 */
	@Test
	void testMapLine() {
		FieldSet fieldSet = new DefaultFieldSet(new String[] { "foo", "bar" });
		assertEquals(fieldSet, mapper.mapFieldSet(fieldSet));
	}

}
