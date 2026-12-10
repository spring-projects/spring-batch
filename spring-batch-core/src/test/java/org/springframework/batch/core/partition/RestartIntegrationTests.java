/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.partition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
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
public class RestartIntegrationTests {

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

	@BeforeEach
	@AfterEach
	void start() {
		ExampleItemReader.fail = false;
	}

	@Test
	void testLaunchJob() throws Exception {

		// Force failure in one of the parallel steps
		ExampleItemReader.fail = true;
		JobParameters jobParameters = new JobParametersBuilder().addString("restart", "yes").toJobParameters();

		int beforeManager = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME='step1:manager'");
		int beforePartition = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME like 'step1:partition%'");

		ExampleItemWriter.clear();
		JobExecution execution = jobOperator.start(job, jobParameters);
		assertEquals(BatchStatus.FAILED, execution.getStatus());
		// Only 4 because the others were in the failed step execution
		assertEquals(4, ExampleItemWriter.getItems().size());

		ExampleItemWriter.clear();
		assertNotNull(jobOperator.start(job, jobParameters));
		// Only 4 because the others were processed in the first attempt
		assertEquals(4, ExampleItemWriter.getItems().size());

		int afterManager = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME='step1:manager'");
		int afterPartition = JdbcTestUtils.countRowsInTableWhere(jdbcClient, "BATCH_STEP_EXECUTION",
				"STEP_NAME like 'step1:partition%'");

		// Two attempts
		assertEquals(2, afterManager - beforeManager);
		// One failure and two successes
		assertEquals(3, afterPartition - beforePartition);

	}

}
