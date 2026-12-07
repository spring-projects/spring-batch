/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.util.Iterator;
import java.util.List;

import org.springframework.core.Ordered;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeSkipListener<T, S> implements SkipListener<T, S> {

	private final OrderedComposite<SkipListener<? super T, ? super S>> listeners = new OrderedComposite<>();

	/**
	 * Public setter for the listeners.
	 * @param listeners list of {@link SkipListener}s to be called when skip events occur.
	 */
	public void setListeners(List<? extends SkipListener<? super T, ? super S>> listeners) {
		this.listeners.setItems(listeners);
	}

	/**
	 * Register additional listener.
	 * @param listener instance of {@link SkipListener} to be registered.
	 */
	public void register(SkipListener<? super T, ? super S> listener) {
		listeners.add(listener);
	}

	/**
	 * Call the registered listeners in order, respecting and prioritising those that
	 * implement {@link Ordered}.
	 * @see SkipListener#onSkipInRead(java.lang.Throwable)
	 */
	@Override
	public void onSkipInRead(Throwable t) {
		for (Iterator<SkipListener<? super T, ? super S>> iterator = listeners.iterator(); iterator.hasNext();) {
			SkipListener<? super T, ? super S> listener = iterator.next();
			listener.onSkipInRead(t);
		}
	}

	/**
	 * Call the registered listeners in order, respecting and prioritising those that
	 * implement {@link Ordered}.
	 * @see SkipListener#onSkipInWrite(java.lang.Object, java.lang.Throwable)
	 */
	@Override
	public void onSkipInWrite(S item, Throwable t) {
		for (Iterator<SkipListener<? super T, ? super S>> iterator = listeners.iterator(); iterator.hasNext();) {
			SkipListener<? super T, ? super S> listener = iterator.next();
			listener.onSkipInWrite(item, t);
		}
	}

	/**
	 * Call the registered listeners in order, respecting and prioritising those that
	 * implement {@link Ordered}.
	 * @see SkipListener#onSkipInWrite(java.lang.Object, java.lang.Throwable)
	 */
	@Override
	public void onSkipInProcess(T item, Throwable t) {
		for (Iterator<SkipListener<? super T, ? super S>> iterator = listeners.iterator(); iterator.hasNext();) {
			SkipListener<? super T, ? super S> listener = iterator.next();
			listener.onSkipInProcess(item, t);
		}
	}

}
