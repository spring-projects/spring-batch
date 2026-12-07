/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.integration.launch;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.integration.handler.AbstractReplyProducingMessageHandler;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandlingException;
import org.springframework.util.Assert;

/**
 * The {@link JobLaunchingGateway} is used to launch Batch Jobs. Internally it delegates
 * to a {@link JobLaunchingMessageHandler}.
 *
 * @author Gunnar Hillert
 * @author Mahmoud Ben Hassine
 * @since 1.3
 */
public class JobLaunchingGateway extends AbstractReplyProducingMessageHandler {

	private final JobLaunchingMessageHandler jobLaunchingMessageHandler;

	/**
	 * Constructor taking a {@link JobOperator} as parameter.
	 * @param jobOperator Must not be null.
	 *
	 */
	public JobLaunchingGateway(JobOperator jobOperator) {
		Assert.notNull(jobOperator, "jobLauncher must not be null.");
		this.jobLaunchingMessageHandler = new JobLaunchingMessageHandler(jobOperator);
	}

	/**
	 * Launches a Batch Job using the provided request {@link Message}. The payload of the
	 * {@link Message} <em>must</em> be an instance of {@link JobLaunchRequest}.
	 * @param requestMessage must not be null.
	 * @return Generally a {@link JobExecution} will always be returned. An exception
	 * ({@link MessageHandlingException}) will only be thrown if there is a failure to
	 * start the job. The cause of the exception will be a {@link JobExecutionException}.
	 * @throws MessageHandlingException when a job cannot be launched
	 */
	@Override
	protected Object handleRequestMessage(Message<?> requestMessage) {

		Assert.notNull(requestMessage, "The provided requestMessage must not be null.");

		final Object payload = requestMessage.getPayload();

		Assert.isInstanceOf(JobLaunchRequest.class, payload, "The payload must be of type JobLaunchRequest.");

		final JobLaunchRequest jobLaunchRequest = (JobLaunchRequest) payload;

		final JobExecution jobExecution;

		try {
			jobExecution = this.jobLaunchingMessageHandler.launch(jobLaunchRequest);
		}
		catch (JobExecutionException e) {
			throw new MessageHandlingException(requestMessage, e);
		}

		return jobExecution;

	}

}
