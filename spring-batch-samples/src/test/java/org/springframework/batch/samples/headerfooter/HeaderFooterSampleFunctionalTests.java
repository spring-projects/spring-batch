/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.headerfooter;

import java.io.BufferedReader;
import java.io.FileReader;

import org.junit.jupiter.api.Test;

import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.springframework.test.util.AssertionErrors.assertTrue;

@SpringJUnitConfig(locations = { "/org/springframework/batch/samples/headerfooter/job/headerFooterSample.xml",
		"/simple-job-launcher-context.xml" })
class HeaderFooterSampleFunctionalTests {

	@Autowired
	@Qualifier("inputResource")
	private Resource input;

	@Autowired
	@Qualifier("outputResource")
	private Resource output;

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Test
	void testJob() throws Exception {
		this.jobOperatorTestUtils.startJob();

		BufferedReader inputReader = new BufferedReader(new FileReader(input.getFile()));
		BufferedReader outputReader = new BufferedReader(new FileReader(output.getFile()));

		// skip initial comment from input file
		inputReader.readLine();

		String line;

		int lineCount = 0;
		while ((line = inputReader.readLine()) != null) {
			lineCount++;
			assertTrue("input line should correspond to output line", outputReader.readLine().contains(line));
		}

		// footer contains the item count
		int itemCount = lineCount - 1; // minus 1 due to header line
		assertTrue("OutputReader did not contain the values specified",
				outputReader.readLine().contains(String.valueOf(itemCount)));

		inputReader.close();
		outputReader.close();
	}

}
