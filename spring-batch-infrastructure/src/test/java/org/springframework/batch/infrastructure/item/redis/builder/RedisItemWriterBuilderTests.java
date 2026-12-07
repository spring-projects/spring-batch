/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.redis.builder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.redis.RedisItemWriter;
import org.springframework.batch.infrastructure.item.redis.builder.RedisItemWriterBuilder;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class RedisItemWriterBuilderTests {

	@Mock
	private RedisTemplate<String, String> redisTemplate;

	private RedisItemKeyMapper itemKeyMapper;

	@BeforeEach
	void setUp() {
		this.itemKeyMapper = new RedisItemKeyMapper();
	}

	@Test
	void testNullRedisTemplate() {
		// given
		final RedisItemWriterBuilder<String, String> builder = new RedisItemWriterBuilder<String, String>()
			.itemKeyMapper(this.itemKeyMapper);

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("RedisTemplate is required.");
	}

	@Test
	void testNullItemKeyMapper() {
		// given
		final RedisItemWriterBuilder<String, String> builder = new RedisItemWriterBuilder<String, String>()
			.redisTemplate(this.redisTemplate);

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("itemKeyMapper is required.");
	}

	@Test
	void testRedisItemWriterBuild() {
		// given
		boolean delete = true;

		// when
		RedisItemWriter<String, String> writer = new RedisItemWriterBuilder<String, String>()
			.redisTemplate(this.redisTemplate)
			.itemKeyMapper(this.itemKeyMapper)
			.delete(delete)
			.build();

		// then
		assertTrue((Boolean) ReflectionTestUtils.getField(writer, "delete"));
		assertEquals(this.itemKeyMapper, ReflectionTestUtils.getField(writer, "itemKeyMapper"));
		assertEquals(this.redisTemplate, ReflectionTestUtils.getField(writer, "redisTemplate"));
	}

	static class RedisItemKeyMapper implements Converter<String, String> {

		@Override
		public String convert(String source) {
			return source;
		}

	}

}
