/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.launch;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.integration.JobSupport;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandlingException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Gunnar Hillert
 * @author Mahmoud Ben Hassine
 * @since 1.3
 *
 */
class JobLaunchingGatewayTests {

	@Test
	void testExceptionRaised() throws Exception {

		final Message<JobLaunchRequest> message = MessageBuilder
			.withPayload(new JobLaunchRequest(new JobSupport("testJob"), JobParameters.EMPTY))
			.build();

		final JobOperator jobOperator = mock();
		when(jobOperator.start(any(Job.class), any(JobParameters.class)))
			.thenThrow(new InvalidJobParametersException("This is a JobExecutionException."));

		JobLaunchingGateway jobLaunchingGateway = new JobLaunchingGateway(jobOperator);
		Exception exception = assertThrows(MessageHandlingException.class,
				() -> jobLaunchingGateway.handleMessage(message));
		assertEquals("This is a JobExecutionException.", exception.getCause().getMessage());
	}

}
