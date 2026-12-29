/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.redis.builder;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.redis.RedisItemReader;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Test class for {@link RedisItemReaderBuilder}.
 *
 * @author Mahmoud Ben Hassine
 * @author Hyunwoo Jung
 */
class RedisItemReaderBuilderTests {

	@Test
	void testRedisItemReaderCreation() {
		// given
		RedisTemplate<String, String> redisTemplate = mock();
		ScanOptions scanOptions = mock();

		// when
		RedisItemReader<String, String> reader = new RedisItemReaderBuilder<String, String>()
			.redisTemplate(redisTemplate)
			.scanOptions(scanOptions)
			.fetchSize(10)
			.build();

		// then
		assertNotNull(reader);
		assertEquals(redisTemplate, ReflectionTestUtils.getField(reader, "redisTemplate"));
		assertEquals(scanOptions, ReflectionTestUtils.getField(reader, "scanOptions"));
		assertEquals(10, ReflectionTestUtils.getField(reader, "fetchSize"));
	}

}
