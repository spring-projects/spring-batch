/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.util.Assert;

/**
 * A base class to implement any {@link ItemWriter} that writes to a key value store using
 * a {@link Converter} to derive a key from an item. If a derived key is null, the item
 * will be skipped and a warning logged.
 *
 * @author David Turanski
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 * @since 2.2
 *
 */
public abstract class KeyValueItemWriter<K, V> implements ItemWriter<V>, InitializingBean {

	private static final Log logger = LogFactory.getLog(KeyValueItemWriter.class);

	protected Converter<V, K> itemKeyMapper;

	protected boolean delete;

	/**
	 * Create a new {@link KeyValueItemWriter} instance.
	 * @param itemKeyMapper the {@link Converter} used to derive a key from an item.
	 * @since 6.0
	 */
	public KeyValueItemWriter(Converter<V, K> itemKeyMapper) {
		Assert.notNull(itemKeyMapper, "itemKeyMapper must not be null");
		this.itemKeyMapper = itemKeyMapper;
	}

	@Override
	public void write(Chunk<? extends V> chunk) throws Exception {
		for (V item : chunk) {
			K key = itemKeyMapper.convert(item);
			writeKeyValue(key, item);
		}
		flush();
	}

	/**
	 * Flush items to the key/value store.
	 * @throws Exception if unable to flush items
	 */
	protected void flush() throws Exception {
	}

	/**
	 * Subclasses implement this method to write each item to key value store
	 * @param key the key
	 * @param value the item
	 */
	protected abstract void writeKeyValue(K key, V value);

	/**
	 * afterPropertiesSet() hook
	 */
	protected abstract void init();

	/**
	 * Set the {@link Converter} to use to derive the key from the item
	 * @param itemKeyMapper the {@link Converter} used to derive a key from an item.
	 * @deprecated since 6.1 in favor of passing the item key mapper to the constructor.
	 * Scheduled for removal in 7.0.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	public void setItemKeyMapper(Converter<V, K> itemKeyMapper) {
		this.itemKeyMapper = itemKeyMapper;
	}

	/**
	 * Sets the delete flag to have the item writer perform deletes
	 * @param delete if true {@link ItemWriter} will perform deletes, if false not to
	 * perform deletes.
	 */
	public void setDelete(boolean delete) {
		this.delete = delete;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		init();
	}

}
