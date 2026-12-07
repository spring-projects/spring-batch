/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.multiline;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.io.FileSystemResource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dan Garrette
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 * @since 2.0
 */
@SpringJUnitConfig(locations = { "/org/springframework/batch/samples/file/multiline/job/multiLine.xml",
		"/simple-job-launcher-context.xml" })
class MultiLineFunctionalTests {

	private static final String INPUT_FILE = "src/main/resources/org/springframework/batch/samples/file/multiline/data/multiLine.txt";

	private static final String OUTPUT_FILE = "target/test-outputs/multiLineOutput.txt";

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Test
	void testLaunchJobWithXmlConfig() throws Exception {
		JobParameters jobParameters = new JobParametersBuilder().addString("inputFile", INPUT_FILE)
			.addString("outputFile", "file:./" + OUTPUT_FILE)
			.toJobParameters();

		// when
		JobExecution jobExecution = this.jobOperatorTestUtils.startJob(jobParameters);

		// then
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
		Path inputFile = new FileSystemResource(INPUT_FILE).getFile().toPath();
		Path outputFile = new FileSystemResource(OUTPUT_FILE).getFile().toPath();
		Assertions.assertLinesMatch(Files.lines(inputFile), Files.lines(outputFile));
	}

	@Test
	public void testLaunchJobWithJavaConfig() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(MultiLineJobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);
		JobParameters jobParameters = new JobParametersBuilder().addString("inputFile", INPUT_FILE)
			.addString("outputFile", "file:./" + OUTPUT_FILE)
			.toJobParameters();

		// when
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		// then
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
		Path inputFile = new FileSystemResource(INPUT_FILE).getFile().toPath();
		Path outputFile = new FileSystemResource(OUTPUT_FILE).getFile().toPath();
		Assertions.assertLinesMatch(Files.lines(inputFile), Files.lines(outputFile));
	}

}
