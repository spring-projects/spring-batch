/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.misc.groovy;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(locations = { "/org/springframework/batch/samples/misc/groovy/job/groovyJob.xml",
		"/simple-job-launcher-context.xml" })
public class GroovyJobFunctionalTests {

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@BeforeEach
	void removeOldData() throws IOException {
		FileUtils.deleteDirectory(new File("target/groovyJob"));
	}

	@Test
	void testLaunchJob() throws Exception {
		assertFalse(new File("target/groovyJob/output/files.zip").exists());
		jobOperatorTestUtils.startJob();
		assertTrue(new File("target/groovyJob/output/files.zip").exists());
	}

}
