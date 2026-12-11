/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.retry;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.samples.domain.trade.internal.GeneratingTradeItemReader;
import org.springframework.batch.samples.support.RetrySampleItemWriter;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that expected number of items have been processed.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 */

@SpringJUnitConfig(
		locations = { "/simple-job-launcher-context.xml", "/org/springframework/batch/samples/retry/retrySample.xml" })
class RetrySampleFunctionalTests {

	@Autowired
	private GeneratingTradeItemReader itemGenerator;

	@Autowired
	private RetrySampleItemWriter<?> itemProcessor;

	@Autowired
	private JobOperatorTestUtils jobOperatorTestUtils;

	@Test
	void testLaunchJobWithXmlConfig() throws Exception {
		this.jobOperatorTestUtils.startJob();
		// items processed = items read + 2 exceptions
		assertEquals(itemGenerator.getLimit() + 2, itemProcessor.getCounter());
	}

	@Test
	public void testLaunchJobWithJavaConfig() throws Exception {
		// given
		ApplicationContext context = new AnnotationConfigApplicationContext(RetrySampleConfiguration.class);
		JobOperator jobOperator = context.getBean(JobOperator.class);
		Job job = context.getBean(Job.class);
		GeneratingTradeItemReader itemGenerator = context.getBean(GeneratingTradeItemReader.class);
		RetrySampleItemWriter<?> itemProcessor = context.getBean(RetrySampleItemWriter.class);

		// when
		JobExecution jobExecution = jobOperator.start(job, JobParameters.EMPTY);

		// then
		assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
		// items processed = items read + 2 exceptions
		assertEquals(itemGenerator.getLimit() + 2, itemProcessor.getCounter());
	}

}
