/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.restart.fail;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.converter.DefaultJobParametersConverter;
import org.springframework.batch.infrastructure.support.PropertiesConverter;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.test.jdbc.JdbcTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Simple restart scenario.
 *
 * @author Robert Kasanicky
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 * @author Yanming Zhou
 */
@SpringJUnitConfig(locations = { "/org/springframework/batch/samples/restart/fail/job/failRestartSample.xml",
		"/simple-job-launcher-context.xml" })
class RestartFunctionalTests {

	private JdbcClient jdbcClient;

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@BeforeTransaction
	void onTearDown() {
		JdbcTestUtils.deleteFromTables(jdbcClient, "TRADE");
	}

	/*
	 * Job fails on first run, because the module throws exception after processing more
	 * than half of the input. On the second run, the job should finish successfully,
	 * because it continues execution where the previous run stopped (module throws
	 * exception after fixed number of processed records).
	 */
	@Test
	void testLaunchJob() throws Exception {
		int before = JdbcTestUtils.countRowsInTable(jdbcClient, "TRADE");

		JobExecution jobExecution = runJobForRestartTest();
		assertEquals(BatchStatus.FAILED, jobExecution.getStatus());

		Throwable ex = jobExecution.getAllFailureExceptions().get(0);
		assertTrue(ex.getMessage().toLowerCase().contains("planned"));

		int medium = JdbcTestUtils.countRowsInTable(jdbcClient, "TRADE");
		// assert based on commit interval = 2
		assertEquals(before + 2, medium);

		jobExecution = runJobForRestartTest();
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

		int after = JdbcTestUtils.countRowsInTable(jdbcClient, "TRADE");

		assertEquals(before + 5, after);
	}

	// load the application context and launch the job
	private JobExecution runJobForRestartTest() throws Exception {
		return jobOperatorTestUtils
			.startJob(new DefaultJobParametersConverter().getJobParameters(PropertiesConverter.stringToProperties(
					"input.file=classpath:org/springframework/batch/samples/restart/fail/data/ImportTradeDataStep.txt")));
	}

}
