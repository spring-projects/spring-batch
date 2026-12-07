/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSet;
import org.springframework.batch.infrastructure.item.file.transform.LineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.Name;

/**
 * @author Dan Garrette
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.0
 */
class PatternMatchingCompositeLineMapperTests {

	@Test
	void testKeyFound() throws Exception {
		Map<String, LineTokenizer> tokenizers = new HashMap<>();
		tokenizers.put("foo*", line -> new DefaultFieldSet(new String[] { "a", "b" }));
		tokenizers.put("bar*", line -> new DefaultFieldSet(new String[] { "c", "d" }));

		Map<String, FieldSetMapper<Name>> fieldSetMappers = new HashMap<>();
		fieldSetMappers.put("foo*", fs -> new Name(fs.readString(0), fs.readString(1), 0));
		fieldSetMappers.put("bar*", fs -> new Name(fs.readString(1), fs.readString(0), 0));
		PatternMatchingCompositeLineMapper<Name> mapper = new PatternMatchingCompositeLineMapper<>(tokenizers,
				fieldSetMappers);

		Name name = mapper.mapLine("bar", 1);
		assertEquals(new Name("d", "c", 0), name);
	}

	@Test
	void testMapperKeyNotFound() {
		Map<String, LineTokenizer> tokenizers = new HashMap<>();
		tokenizers.put("foo*", line -> new DefaultFieldSet(new String[] { "a", "b" }));
		tokenizers.put("bar*", line -> new DefaultFieldSet(new String[] { "c", "d" }));

		Map<String, FieldSetMapper<Name>> fieldSetMappers = new HashMap<>();
		fieldSetMappers.put("foo*", fs -> new Name(fs.readString(0), fs.readString(1), 0));

		PatternMatchingCompositeLineMapper<Name> mapper = new PatternMatchingCompositeLineMapper<>(tokenizers,
				fieldSetMappers);

		assertThrows(IllegalStateException.class, () -> mapper.mapLine("bar", 1));
	}

}
