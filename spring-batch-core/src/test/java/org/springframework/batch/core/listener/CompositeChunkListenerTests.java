/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.scope.context.ChunkContext;

/**
 * @author Lucas Ward
 * @author Michael Minella
 * @author Will Schipp
 *
 */
class CompositeChunkListenerTests {

	ChunkListener listener;

	CompositeChunkListener compositeListener;

	ChunkContext chunkContext;

	@BeforeEach
	void setUp() {
		chunkContext = new ChunkContext(null);
		listener = mock();
		compositeListener = new CompositeChunkListener();
		compositeListener.register(listener);
	}

	@Test
	void testBeforeChunk() {
		listener.beforeChunk(chunkContext);
		compositeListener.beforeChunk(chunkContext);
	}

	@Test
	void testAfterChunk() {
		listener.afterChunk(chunkContext);
		compositeListener.afterChunk(chunkContext);
	}

	@Test
	void testAfterChunkFailed() {
		ChunkContext context = new ChunkContext(null);
		listener.afterChunkError(context);
		compositeListener.afterChunkError(context);
	}

}
