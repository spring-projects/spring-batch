/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.launch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.integration.JobSupport;
import org.springframework.batch.integration.step.TestTasklet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandlingException;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.PollableChannel;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Gunnar Hillert
 * @since 1.3
 *
 */
@SpringJUnitConfig
class JobLaunchingGatewayIntegrationTests {

	@Autowired
	@Qualifier("requests")
	private MessageChannel requestChannel;

	@Autowired
	@Qualifier("response")
	private PollableChannel responseChannel;

	@Autowired
	private TestTasklet tasklet;

	@Autowired
	private Job testJob;

	private final JobSupport job = new JobSupport("testJob");

	@BeforeEach
	void setUp() {
		Object message = "";
		while (message != null) {
			message = responseChannel.receive(10L);
		}
	}

	@Test
	@DirtiesContext
	@SuppressWarnings("unchecked")
	void testNoReply() {
		GenericMessage<JobLaunchRequest> trigger = new GenericMessage<>(new JobLaunchRequest(job, new JobParameters()));
		Exception exception = assertThrows(MessagingException.class, () -> requestChannel.send(trigger));
		String message = exception.getCause().getMessage();
		assertTrue(message.contains("replyChannel"), "Wrong message: " + message);

		Message<JobExecution> executionMessage = (Message<JobExecution>) responseChannel.receive(1000);
		assertNull(executionMessage, "JobExecution message received when no return address set");
	}

	@SuppressWarnings("unchecked")
	@Test
	@DirtiesContext
	void testReply() {
		JobParametersBuilder builder = new JobParametersBuilder();
		builder.addString("dontclash", "12");
		Map<String, Object> map = new HashMap<>();
		map.put(MessageHeaders.REPLY_CHANNEL, "response");
		MessageHeaders headers = new MessageHeaders(map);
		GenericMessage<JobLaunchRequest> trigger = new GenericMessage<>(
				new JobLaunchRequest(job, builder.toJobParameters()), headers);
		requestChannel.send(trigger);
		Message<JobExecution> executionMessage = (Message<JobExecution>) responseChannel.receive(1000);

		assertNotNull(executionMessage, "No response received");
		JobExecution execution = executionMessage.getPayload();
		assertNotNull(execution, "JobExecution not returned");
	}

	@Test
	@DirtiesContext
	@SuppressWarnings("unchecked")
	void testWrongPayload() {

		final Message<String> stringMessage = MessageBuilder.withPayload("just text").build();
		Exception exception = assertThrows(MessageHandlingException.class, () -> requestChannel.send(stringMessage));
		String message = exception.getCause().getMessage();
		assertTrue(message.contains("The payload must be of type JobLaunchRequest."), "Wrong message: " + message);

		Message<JobExecution> executionMessage = (Message<JobExecution>) responseChannel.receive(1000);
		assertNull(executionMessage, "JobExecution message received when no return address set");
	}

	@Test
	@DirtiesContext
	@SuppressWarnings("unchecked")
	void testExceptionRaised() {

		this.tasklet.setFail(true);

		JobParametersBuilder builder = new JobParametersBuilder();
		builder.addString("dontclash", "12");
		Map<String, Object> map = new HashMap<>();
		map.put(MessageHeaders.REPLY_CHANNEL, "response");
		MessageHeaders headers = new MessageHeaders(map);
		GenericMessage<JobLaunchRequest> trigger = new GenericMessage<>(
				new JobLaunchRequest(testJob, builder.toJobParameters()), headers);
		requestChannel.send(trigger);

		Message<JobExecution> executionMessage = (Message<JobExecution>) responseChannel.receive(1000);

		assertNotNull(executionMessage, "No response received");

		JobExecution execution = executionMessage.getPayload();
		assertNotNull(execution, "JobExecution not returned");

		assertEquals(ExitStatus.FAILED.getExitCode(), execution.getExitStatus().getExitCode());

	}

}
