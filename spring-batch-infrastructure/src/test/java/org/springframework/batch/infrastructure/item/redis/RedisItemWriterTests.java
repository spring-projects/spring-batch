/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.redis.RedisItemWriter;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.redis.core.RedisTemplate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class RedisItemWriterTests {

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private RedisTemplate<String, String> redisTemplate;

	private RedisItemWriter<String, String> redisItemWriter;

	@BeforeEach
	public void setup() {
		this.redisItemWriter = new RedisItemWriter<>(new RedisItemKeyMapper(), this.redisTemplate);
	}

	@Test
	void shouldWriteToRedisDatabaseUsingKeyValue() {
		this.redisItemWriter.writeKeyValue("oneKey", "oneValue");
		verify(this.redisTemplate.opsForValue()).set("oneKey", "oneValue");
	}

	@Test
	void shouldWriteAllItemsToRedis() throws Exception {
		Chunk<String> items = new Chunk<>("val1", "val2");
		this.redisItemWriter.write(items);
		verify(this.redisTemplate.opsForValue()).set(items.getItems().get(0), items.getItems().get(0));
		verify(this.redisTemplate.opsForValue()).set(items.getItems().get(1), items.getItems().get(1));
	}

	static class RedisItemKeyMapper implements Converter<String, String> {

		@Override
		public String convert(String source) {
			return source;
		}

	}

}
