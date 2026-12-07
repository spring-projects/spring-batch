/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.PassThroughItemProcessor;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Mahmoud Ben Hassine
 */
class RemoteChunkingWorkerBuilderTests {

	private final ItemProcessor<String, String> itemProcessor = new PassThroughItemProcessor<>();

	private final ItemWriter<String> itemWriter = items -> {
	};

	@Test
	void itemProcessorMustNotBeNull() {
		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class,
				() -> new RemoteChunkingWorkerBuilder<String, String>().itemProcessor(null).build());

		// then
		assertThat(expectedException).hasMessage("itemProcessor must not be null");
	}

	@Test
	void itemWriterMustNotBeNull() {
		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class,
				() -> new RemoteChunkingWorkerBuilder<String, String>().itemWriter(null).build());

		// then
		assertThat(expectedException).hasMessage("itemWriter must not be null");
	}

	@Test
	void inputChannelMustNotBeNull() {
		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class,
				() -> new RemoteChunkingWorkerBuilder<String, String>().inputChannel(null).build());

		// then
		assertThat(expectedException).hasMessage("inputChannel must not be null");
	}

	@Test
	void outputChannelMustNotBeNull() {
		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class,
				() -> new RemoteChunkingWorkerBuilder<String, String>().outputChannel(null).build());

		// then
		assertThat(expectedException).hasMessage("outputChannel must not be null");
	}

	@Test
	void testMandatoryItemWriter() {
		// given
		RemoteChunkingWorkerBuilder<String, String> builder = new RemoteChunkingWorkerBuilder<>();

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("An ItemWriter must be provided");
	}

	@Test
	void testMandatoryInputChannel() {
		// given
		RemoteChunkingWorkerBuilder<String, String> builder = new RemoteChunkingWorkerBuilder<String, String>()
			.itemWriter(items -> {
			});

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("An InputChannel must be provided");
	}

	@Test
	void testMandatoryOutputChannel() {
		// given
		RemoteChunkingWorkerBuilder<String, String> builder = new RemoteChunkingWorkerBuilder<String, String>()
			.itemWriter(items -> {
			})
			.inputChannel(new DirectChannel());

		// when
		final Exception expectedException = assertThrows(IllegalArgumentException.class, builder::build);

		// then
		assertThat(expectedException).hasMessage("An OutputChannel must be provided");
	}

	@Test
	void testIntegrationFlowCreation() {
		// given
		DirectChannel inputChannel = new DirectChannel();
		DirectChannel outputChannel = new DirectChannel();
		RemoteChunkingWorkerBuilder<String, String> builder = new RemoteChunkingWorkerBuilder<String, String>()
			.itemProcessor(this.itemProcessor)
			.itemWriter(this.itemWriter)
			.inputChannel(inputChannel)
			.outputChannel(outputChannel);

		// when
		IntegrationFlow integrationFlow = builder.build();

		// then
		assertNotNull(integrationFlow);
	}

}
