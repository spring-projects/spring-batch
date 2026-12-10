/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.common;

import javax.sql.DataSource;

import org.springframework.batch.infrastructure.item.ItemProcessor;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.Assert;

/**
 * Marks the input row as 'processed'. (This change will rollback if there is problem
 * later)
 *
 * @param <T> item type
 * @see StagingItemReader
 * @see StagingItemWriter
 * @see ProcessIndicatorItemWrapper
 * @author Robert Kasanicky
 * @author Yanming Zhou
 */
public class StagingItemProcessor<T> implements ItemProcessor<ProcessIndicatorItemWrapper<T>, T>, InitializingBean {

	private JdbcClient jdbcClient;

	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.state(jdbcClient != null, "Either jdbcClient or dataSource must be set");
	}

	/**
	 * Use the technical identifier to mark the input row as processed and return
	 * unwrapped item.
	 */
	@Override
	public @Nullable T process(ProcessIndicatorItemWrapper<T> wrapper) throws Exception {

		int count = jdbcClient.sql("UPDATE BATCH_STAGING SET PROCESSED=? WHERE ID=? AND PROCESSED=?")
			.params(StagingItemWriter.DONE, wrapper.getId(), StagingItemWriter.NEW)
			.update();
		if (count != 1) {
			throw new OptimisticLockingFailureException("The staging record with ID=" + wrapper.getId()
					+ " was updated concurrently when trying to mark as complete (updated " + count + " records.");
		}
		return wrapper.getItem();
	}

}
