/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.petclinic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringJUnitConfig(locations = { "/simple-job-launcher-context.xml",
		"/org/springframework/batch/samples/petclinic/job/ownersExportJob.xml" })
class PetClinicJobFunctionalTests {

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@BeforeEach
	@AfterEach
	public void deleteOwnersFile() throws IOException {
		Files.deleteIfExists(Paths.get("owners.csv"));
	}

	@Test
	void testLaunchJobWithXmlConfiguration() throws Exception {
		// when
		JobExecution jobExecution = jobOperatorTestUtils.startJob();

		// then
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
	}

	@Test
	void testLaunchJobWithJavaConfiguration() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(OwnersExportJobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);

		// when
		JobExecution jobExecution = jobOperator.start(job, JobParameters.EMPTY);

		// then
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
	}

}
