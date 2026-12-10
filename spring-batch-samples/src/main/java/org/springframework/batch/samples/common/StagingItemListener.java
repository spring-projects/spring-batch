/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.common;

import javax.sql.DataSource;

import org.springframework.batch.core.listener.StepListenerSupport;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.Assert;

/**
 * Thread-safe database {@link ItemReader} implementing the process indicator pattern.
 */
public class StagingItemListener extends StepListenerSupport<Long, Long> implements InitializingBean {

	private JdbcClient jdbcClient;

	public void setDataSource(DataSource dataSource) {
		jdbcClient = JdbcClient.create(dataSource);
	}

	@Override
	public final void afterPropertiesSet() throws Exception {
		Assert.state(jdbcClient != null, "You must provide a DataSource.");
	}

	@Override
	public void afterRead(Long id) {
		int count = jdbcClient.sql("UPDATE BATCH_STAGING SET PROCESSED=? WHERE ID=? AND PROCESSED=?")
			.params(StagingItemWriter.DONE, id, StagingItemWriter.NEW)
			.update();
		if (count != 1) {
			throw new OptimisticLockingFailureException("The staging record with ID=" + id
					+ " was updated concurrently when trying to mark as complete (updated " + count + " records.");
		}
	}

}
