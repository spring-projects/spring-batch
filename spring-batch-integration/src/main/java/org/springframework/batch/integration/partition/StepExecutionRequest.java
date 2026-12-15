/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.partition;

import java.io.Serializable;

/**
 * Class encapsulating information required to request a step execution in a remote
 * partitioning setup.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class StepExecutionRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	private final long stepExecutionId;

	private final String stepName;

	private StepExecutionRequest() {
		// For Jackson deserialization
		this.stepName = "";
		this.stepExecutionId = 0;
	}

	/**
	 * Create a new {@link StepExecutionRequest} instance.
	 * @param stepName the name of the step to execute
	 * @param stepExecutionId the id of the step execution
	 */
	public StepExecutionRequest(String stepName, long stepExecutionId) {
		this.stepName = stepName;
		this.stepExecutionId = stepExecutionId;
	}

	public Long getStepExecutionId() {
		return stepExecutionId;
	}

	public String getStepName() {
		return stepName;
	}

	@Override
	public String toString() {
		return String.format("StepExecutionRequest: [stepExecutionId=%d, stepName=%s]", stepExecutionId, stepName);
	}

}
