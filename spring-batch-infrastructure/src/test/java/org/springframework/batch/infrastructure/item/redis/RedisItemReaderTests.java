/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.redis;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.SessionCallback;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisItemReaderTests {

	@Mock(answer = Answers.RETURNS_DEEP_STUBS)
	private RedisTemplate<String, String> redisTemplate;

	@Mock
	private ScanOptions scanOptions;

	@Mock
	private Cursor<String> cursor;

	private List<String> results;

	@BeforeEach
	void setUp() {
		this.results = new ArrayList<>();
		when(this.redisTemplate.executePipelined(any(SessionCallback.class))).thenAnswer(invocation -> {
			SessionCallback<?> sessionCallback = invocation.getArgument(0);
			sessionCallback.execute(this.redisTemplate);
			return this.results;
		});
	}

	@Test
	void testRead() throws Exception {
		// given
		when(this.redisTemplate.scan(this.scanOptions)).thenReturn(this.cursor);
		when(this.cursor.hasNext()).thenReturn(true, true, false);
		when(this.cursor.next()).thenReturn("person:1", "person:2");
		when(this.redisTemplate.opsForValue().get("person:1")).thenAnswer(invocation -> {
			results.add("foo");
			return null;
		});
		when(this.redisTemplate.opsForValue().get("person:2")).thenAnswer(invocation -> {
			results.add("bar");
			return null;
		});

		RedisItemReader<String, String> redisItemReader = new RedisItemReader<>(this.redisTemplate, this.scanOptions,
				10);
		redisItemReader.open(new ExecutionContext());

		// when
		String item1 = redisItemReader.read();
		String item2 = redisItemReader.read();
		String item3 = redisItemReader.read();

		// then
		Assertions.assertEquals("foo", item1);
		Assertions.assertEquals("bar", item2);
		Assertions.assertNull(item3);
	}

}
