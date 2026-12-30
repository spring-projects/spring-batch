/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.json;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 */
class JsonFunctionalTests {

	@TempDir
	private Path tempDirectory;

	public static final String INPUT_FILE = "org/springframework/batch/samples/file/json/data/trades.json";

	public static final String OUTPUT_FILE = "target/test-outputs/trades.json";

	@Test
	void testJsonReadingAndWriting() throws Exception {
		ApplicationContext context = new AnnotationConfigApplicationContext(JsonJobConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);
		JobParameters jobParameters = new JobParametersBuilder().addString("inputFile", INPUT_FILE)
			.addString("outputFile", "file:./" + OUTPUT_FILE)
			.toJobParameters();
		JobExecution jobExecution = jobOperator.start(job, jobParameters);

		assertEquals(ExitStatus.COMPLETED.getExitCode(), jobExecution.getExitStatus().getExitCode());
		assertFileEquals(new File("src/main/resources/" + INPUT_FILE), new File(OUTPUT_FILE));
	}

	@Test
	void testFileComparisonNormalizesCrLfInExpectedFile() throws Exception {
		Path expected = this.tempDirectory.resolve("expected.json");
		Path actual = this.tempDirectory.resolve("actual.json");
		String json = "[\n {\"id\":1}\n]\n";
		Files.writeString(expected, json.replace("\n", "\r\n"));
		Files.writeString(actual, json);

		assertFileEquals(expected.toFile(), actual.toFile());
	}

	@Test
	void testFileComparisonDoesNotNormalizeActualFile() throws Exception {
		Path expected = this.tempDirectory.resolve("expected.json");
		Path actual = this.tempDirectory.resolve("actual.json");
		String json = "[\n {\"id\":1}\n]\n";
		Files.writeString(expected, json);
		Files.writeString(actual, json.replace("\n", "\r\n"));

		assertThrows(AssertionError.class, () -> assertFileEquals(expected.toFile(), actual.toFile()));
	}

	private void assertFileEquals(File expected, File actual) throws Exception {
		String expectedContent = Files.readString(expected.toPath()).replace("\r\n", "\n");
		String actualContent = Files.readString(actual.toPath());
		assertEquals(expectedContent, actualContent);
	}

}
