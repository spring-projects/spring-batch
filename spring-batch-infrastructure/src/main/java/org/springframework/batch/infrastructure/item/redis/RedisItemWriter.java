/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.redis;

import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.KeyValueItemWriter;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.Assert;

/**
 * <p>
 * An {@link ItemWriter} implementation for Redis using a {@link RedisTemplate} .
 * </p>
 *
 * @author Santiago Molano
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 * @since 5.1
 */
public class RedisItemWriter<K, T> extends KeyValueItemWriter<K, T> {

	private RedisTemplate<K, T> redisTemplate;

	/**
	 * Create a new {@link RedisItemWriter}.
	 * @param itemKeyMapper the {@link Converter} used to derive a key from an item.
	 * @param redisTemplate the {@link RedisTemplate} to use to interact with Redis.
	 * @since 6.0
	 */
	public RedisItemWriter(Converter<T, K> itemKeyMapper, RedisTemplate<K, T> redisTemplate) {
		super(itemKeyMapper);
		Assert.notNull(redisTemplate, "RedisTemplate must not be null");
		this.redisTemplate = redisTemplate;
	}

	@Override
	protected void writeKeyValue(K key, T value) {
		if (this.delete) {
			this.redisTemplate.delete(key);
		}
		else {
			this.redisTemplate.opsForValue().set(key, value);
		}
	}

	@Override
	protected void init() {
		Assert.notNull(this.redisTemplate, "RedisTemplate must not be null");
	}

	/**
	 * Set the {@link RedisTemplate} to use.
	 * @param redisTemplate the template to use
	 * @deprecated since 6.1 in favor of passing the redis template to the constructor.
	 * Scheduled for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	public void setRedisTemplate(RedisTemplate<K, T> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

}
