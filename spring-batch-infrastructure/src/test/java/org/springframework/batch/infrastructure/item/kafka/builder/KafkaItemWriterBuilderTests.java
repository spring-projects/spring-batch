/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.kafka.builder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.item.kafka.KafkaItemWriter;
import org.springframework.batch.infrastructure.item.kafka.builder.KafkaItemWriterBuilder;
import org.springframework.core.convert.converter.Converter;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Mathieu Ouellet
 * @author Mahmoud Ben Hassine
 */
@ExtendWith(MockitoExtension.class)
class KafkaItemWriterBuilderTests {

	@Mock
	private KafkaTemplate<String, String> kafkaTemplate;

	private KafkaItemKeyMapper itemKeyMapper;

	@BeforeEach
	void setUp() {
		this.itemKeyMapper = new KafkaItemKeyMapper();
	}

	@Test
	void testNullKafkaTemplate() {
		// given
		final KafkaItemWriterBuilder<String, String> builder = new KafkaItemWriterBuilder<String, String>()
			.itemKeyMapper(this.itemKeyMapper);

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("kafkaTemplate is required.");
	}

	@Test
	void testNullItemKeyMapper() {
		// given
		final KafkaItemWriterBuilder<String, String> builder = new KafkaItemWriterBuilder<String, String>()
			.kafkaTemplate(this.kafkaTemplate);

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("itemKeyMapper is required.");
	}

	@Test
	void testKafkaItemWriterBuild() {
		// given
		boolean delete = true;
		long timeout = 10L;

		// when
		KafkaItemWriter<String, String> writer = new KafkaItemWriterBuilder<String, String>()
			.kafkaTemplate(this.kafkaTemplate)
			.itemKeyMapper(this.itemKeyMapper)
			.delete(delete)
			.timeout(timeout)
			.build();

		// then
		assertTrue((Boolean) ReflectionTestUtils.getField(writer, "delete"));
		assertEquals(timeout, ReflectionTestUtils.getField(writer, "timeout"));
		assertEquals(this.itemKeyMapper, ReflectionTestUtils.getField(writer, "itemKeyMapper"));
		assertEquals(this.kafkaTemplate, ReflectionTestUtils.getField(writer, "kafkaTemplate"));
	}

	static class KafkaItemKeyMapper implements Converter<String, String> {

		@Override
		public String convert(String source) {
			return source;
		}

	}

}
