/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core;

/**
 * Class that defines the Spring Batch constants.
 *
 * @author Yanming Zhou
 * @since 6.1
 */
public final class BatchConstants {

	/**
	 * The key to use in the execution context for whether step is executed.
	 */
	public static final String BATCH_EXECUTED = "batch.executed";

	/**
	 * The key to use in the execution context for whether job or step is recovered.
	 */
	public static final String BATCH_RECOVERED = "batch.recovered";

	/**
	 * The key to use in the execution context for whether step is restarted.
	 */
	public static final String BATCH_RESTART = "batch.restart";

	/**
	 * The key to use in the execution context for step type.
	 */
	public static final String BATCH_STEP_TYPE = "batch.stepType";

	/**
	 * The key to use in the execution context for tasklet type.
	 */
	public static final String BATCH_TASKLET_TYPE = "batch.taskletType";

	/**
	 * The key to use in the execution context for batch version.
	 */
	public static final String BATCH_VERSION = "batch.version";

	private BatchConstants() {
	}

}