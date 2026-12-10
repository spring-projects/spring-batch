/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.jobstep;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.jdbc.JdbcTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Sample using a step to launch a job.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 * @author Yanming Zhou
 */

@SpringJUnitConfig(locations = { "classpath:/org/springframework/batch/samples/jobstep/job/jobStepSample.xml",
		"classpath:/simple-job-launcher-context.xml" })
class JobStepFunctionalTests {

	@Autowired
	private Job jobStepJob;

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	private JdbcClient jdbcClient;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcClient = JdbcClient.create(dataSource);
	}

	@Test
	void testJobLaunch() throws Exception {
		jobOperatorTestUtils.setJob(jobStepJob);
		JdbcTestUtils.deleteFromTables(jdbcClient, "TRADE");

		JobParameters jobParameters = new JobParametersBuilder()
			.addString("input.file", "org/springframework/batch/samples/jobstep/data/ImportTradeDataStep.txt")
			.toJobParameters();
		jobOperatorTestUtils.startJob(jobParameters);

		int after = JdbcTestUtils.countRowsInTable(jdbcClient, "TRADE");
		assertEquals(5, after);
	}

}
