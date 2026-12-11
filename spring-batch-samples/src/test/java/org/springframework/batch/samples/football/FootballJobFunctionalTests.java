/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.football;

import javax.sql.DataSource;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.jdbc.JdbcTestUtils;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(locations = { "/simple-job-launcher-context.xml",
		"/org/springframework/batch/samples/football/job/footballJob.xml" })
@Disabled("Flaky in CI with HSQLDB")
class FootballJobFunctionalTests {

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	private JdbcTemplate jdbcTemplate;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	@Test
	void testLaunchJobWithXmlConfiguration() throws Exception {
		JdbcTestUtils.deleteFromTables(jdbcTemplate, "PLAYERS", "GAMES", "PLAYER_SUMMARY");

		jobOperatorTestUtils.startJob();

		int count = JdbcTestUtils.countRowsInTable(jdbcTemplate, "PLAYER_SUMMARY");
		assertTrue(count > 0);
	}

	@Test
	void testLaunchJobWithJavaConfiguration() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(FootballJobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);

		// when
		jobOperator.start(job, JobParameters.EMPTY);

		// then
		int count = JdbcTestUtils.countRowsInTable(new JdbcTemplate(context.getBean(DataSource.class)),
				"PLAYER_SUMMARY");
		assertTrue(count > 0);
	}

	@Test
	void testLaunchJobWithParallelStepsWithJavaConfiguration() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(
				FootballJobParallelStepsConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);

		// when
		jobOperator.start(job, JobParameters.EMPTY);

		// then
		int count = JdbcTestUtils.countRowsInTable(new JdbcTemplate(context.getBean(DataSource.class)),
				"PLAYER_SUMMARY");
		assertTrue(count > 0);
	}

}
