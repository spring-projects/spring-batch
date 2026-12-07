/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.aot;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.batch.integration.chunk.ChunkRequest;
import org.springframework.batch.integration.chunk.ChunkResponse;
import org.springframework.batch.integration.partition.MessageChannelPartitionHandler;
import org.springframework.batch.integration.partition.StepExecutionRequest;
import org.springframework.batch.integration.partition.StepExecutionRequestHandler;

/**
 * AOT hints for Spring Batch integration module.
 *
 * @author Mahmoud Ben Hassine
 * @author Andrey Litvitski
 * @since 5.0.1
 */
public class IntegrationRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		// reflection hints
		hints.reflection().registerType(ChunkRequest.class);
		hints.reflection().registerType(ChunkResponse.class);
		hints.reflection().registerType(StepExecutionRequestHandler.class);
		hints.reflection().registerType(MessageChannelPartitionHandler.class);

		// serialization hints
		hints.serialization().registerType(ChunkRequest.class);
		hints.serialization().registerType(ChunkResponse.class);
		hints.serialization().registerType(StepExecutionRequest.class);
	}

}
