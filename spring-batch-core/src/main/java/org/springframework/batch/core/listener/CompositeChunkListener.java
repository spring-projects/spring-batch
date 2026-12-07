/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.core.Ordered;

/**
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeChunkListener<I, O> implements ChunkListener<I, O> {

	private final OrderedComposite<ChunkListener<I, O>> listeners = new OrderedComposite<>();

	/**
	 * Default constructor
	 */
	public CompositeChunkListener() {

	}

	/**
	 * Convenience constructor for setting the {@link ChunkListener}s.
	 * @param listeners list of {@link ChunkListener}.
	 */
	public CompositeChunkListener(List<? extends ChunkListener<I, O>> listeners) {
		setListeners(listeners);
	}

	/**
	 * Convenience constructor for setting the {@link ChunkListener}s.
	 * @param listeners array of {@link ChunkListener}.
	 */
	@SafeVarargs
	public CompositeChunkListener(ChunkListener<I, O>... listeners) {
		this(Arrays.asList(listeners));
	}

	/**
	 * Public setter for the listeners.
	 * @param listeners list of {@link ChunkListener}.
	 */
	public void setListeners(List<? extends ChunkListener<I, O>> listeners) {
		this.listeners.setItems(listeners);
	}

	/**
	 * Register additional listener.
	 * @param chunkListener instance of {@link ChunkListener}.
	 */
	public void register(ChunkListener<I, O> chunkListener) {
		listeners.add(chunkListener);
	}

	/**
	 * Call the registered listeners in reverse order.
	 *
	 * @see ChunkListener#afterChunk(ChunkContext context)
	 * @deprecated since 6.0, use {@link #afterChunk(Chunk)} instead. Scheduled for
	 * removal in 6.2 or later.
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	@Override
	public void afterChunk(ChunkContext context) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.reverse(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.afterChunk(context);
		}
	}

	/**
	 * Call the registered listeners in reverse order.
	 *
	 * @see ChunkListener#afterChunk(Chunk)
	 */
	@Override
	public void afterChunk(Chunk<O> chunk) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.reverse(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.afterChunk(chunk);
		}
	}

	/**
	 * Call the registered listeners in order, respecting and prioritizing those that
	 * implement {@link Ordered}.
	 *
	 * @see ChunkListener#beforeChunk(ChunkContext context)
	 * @deprecated since 6.0, use {@link #beforeChunk(Chunk)} instead. Scheduled for
	 * removal in 6.2 or later.
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	@Override
	public void beforeChunk(ChunkContext context) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.iterator(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.beforeChunk(context);
		}
	}

	/**
	 * Call the registered listeners in order, respecting and prioritizing those that
	 * implement {@link Ordered}.
	 *
	 * @see ChunkListener#beforeChunk(Chunk chunk)
	 */
	@Override
	public void beforeChunk(Chunk<I> chunk) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.iterator(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.beforeChunk(chunk);
		}
	}

	/**
	 * Call the registered listeners in reverse order.
	 *
	 * @see ChunkListener#afterChunkError(ChunkContext context)
	 * @deprecated since 6.0, use {@link #onChunkError(Exception,Chunk)} instead.
	 * Scheduled for removal in 6.2 or later.
	 */
	@Deprecated(since = "6.0", forRemoval = true)
	@Override
	public void afterChunkError(ChunkContext context) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.reverse(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.afterChunkError(context);
		}
	}

	/**
	 * Call the registered listeners in reverse order.
	 *
	 * @see ChunkListener#onChunkError(Exception, Chunk)
	 */
	@Override
	public void onChunkError(Exception exception, Chunk<O> chunk) {
		for (Iterator<ChunkListener<I, O>> iterator = listeners.reverse(); iterator.hasNext();) {
			ChunkListener<I, O> listener = iterator.next();
			listener.onChunkError(exception, chunk);
		}
	}

}
