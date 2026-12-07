/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.mapping;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.DefaultFieldSet;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.batch.infrastructure.item.file.transform.LineTokenizer;

/**
 * Tests for {@link DefaultLineMapper}.
 */
class DefaultLineMapperTests {

	private final DefaultLineMapper<String> tested = new DefaultLineMapper<>();

	@Test
	void testMandatoryTokenizer() {
		assertThrows(IllegalStateException.class, tested::afterPropertiesSet);
	}

	@Test
	void testMandatoryMapper() {
		tested.setLineTokenizer(new DelimitedLineTokenizer());
		assertThrows(IllegalStateException.class, tested::afterPropertiesSet);
	}

	@Test
	void testMapping() throws Exception {
		final String line = "TEST";
		final FieldSet fs = new DefaultFieldSet(new String[] { "token1", "token2" });
		final String item = "ITEM";

		LineTokenizer tokenizer = mock();
		when(tokenizer.tokenize(line)).thenReturn(fs);

		@SuppressWarnings("unchecked")
		FieldSetMapper<String> fsMapper = mock();
		when(fsMapper.mapFieldSet(fs)).thenReturn(item);

		tested.setLineTokenizer(tokenizer);
		tested.setFieldSetMapper(fsMapper);

		assertSame(item, tested.mapLine(line, 1));

	}

}
