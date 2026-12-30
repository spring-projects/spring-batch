/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.file.patternmatching;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertLinesMatch;

@SpringJUnitConfig(locations = { "/org/springframework/batch/samples/file/patternmatching/job/multilineOrderJob.xml",
		"/simple-job-launcher-context.xml" })
class PatternMatchingJobFunctionalTests {

	private static final String ACTUAL = "target/test-outputs/multilineOrderOutput.txt";

	private static final String EXPECTED = "src/main/resources/org/springframework/batch/samples/file/patternmatching/data/multilineOrderOutput.txt";

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Test
	void testJobLaunch() throws Exception {
		this.jobOperatorTestUtils.startJob();
		Path expectedFile = new FileSystemResource(EXPECTED).getFile().toPath();
		Path actualFile = new FileSystemResource(ACTUAL).getFile().toPath();
		assertLinesMatch(Files.lines(expectedFile), Files.lines(actualFile));
	}

}
