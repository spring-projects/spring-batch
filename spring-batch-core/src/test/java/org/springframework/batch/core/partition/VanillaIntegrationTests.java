/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.jdbc.JdbcTestUtils;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Yanming Zhou
 *
 */
@SpringJUnitConfig(locations = "launch-context.xml")
public class VanillaIntegrationTests {

	@Autowired
	private JobOperator jobOperator;

	@Autowired
	private Job job;

	private JdbcClient jdbcClient;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@Test
	void testSimpleProperties() {
		assertNotNull(jobOperator);
	}

	@Test
	void testLaunchJob() throws Exception {
		int beforeManager = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME='step1:manager'");
		int beforePartition = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME like 'step1:partition%'");
		assertNotNull(jobOperator.start(job, new JobParameters()));
		int afterManager = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME='step1:manager'");
		int afterPartition = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME like 'step1:partition%'");
		assertEquals(1, afterManager - beforeManager);
		// Should be same as grid size in step splitter
		assertEquals(2, afterPartition - beforePartition);
	}

}
