/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.loop;

import org.junit.jupiter.api.Test;

import org.springframework.batch.samples.domain.trade.internal.ItemTrackingTradeItemWriter;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that expected number of items have been processed.
 *
 * @author Dan Garrette
 * @author Glenn Renfro
 * @author Mahmoud Ben Hassine
 * @since 2.0
 */

@SpringJUnitConfig(locations = { "/simple-job-launcher-context.xml",
		"/org/springframework/batch/samples/loop/loopFlowSample.xml" })
class LoopFlowSampleFunctionalTests {

	@Autowired
	private ItemTrackingTradeItemWriter itemWriter;

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Test
	void testJobLaunch() throws Exception {
		this.jobOperatorTestUtils.startJob();
		// items processed = items read + 2 exceptions
		assertEquals(10, itemWriter.getItems().size());
	}

}
