/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.repeat.listener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.RepeatListener;

/**
 * Allows a user to register one or more RepeatListeners to be notified on batch events.
 *
 * @author Dave Syer
 *
 */
public class CompositeRepeatListener implements RepeatListener {

	private List<RepeatListener> listeners = new ArrayList<>();

	/**
	 * Default constructor
	 */
	public CompositeRepeatListener() {

	}

	/**
	 * Convenience constructor for setting the {@link RepeatListener}s.
	 * @param listeners {@link List} of RepeatListeners to be used by the
	 * CompositeRepeatListener.
	 */
	public CompositeRepeatListener(List<RepeatListener> listeners) {
		setListeners(listeners);
	}

	/**
	 * Convenience constructor for setting the {@link RepeatListener}s.
	 * @param listeners array of RepeatListeners to be used by the
	 * CompositeRepeatListener.
	 */
	public CompositeRepeatListener(RepeatListener... listeners) {
		setListeners(listeners);
	}

	/**
	 * Public setter for the listeners.
	 * @param listeners {@link List} of RepeatListeners to be used by the
	 * CompositeRepeatListener.
	 */
	public void setListeners(List<RepeatListener> listeners) {
		this.listeners = listeners;
	}

	/**
	 * Public setter for the listeners.
	 * @param listeners array of RepeatListeners to be used by the
	 * CompositeRepeatListener.
	 */
	public void setListeners(RepeatListener[] listeners) {
		this.listeners = Arrays.asList(listeners);
	}

	/**
	 * Register additional listener.
	 * @param listener the RepeatListener to be added to the list of listeners to be
	 * notified.
	 */
	public void register(RepeatListener listener) {
		if (!listeners.contains(listener)) {
			listeners.add(listener);
		}
	}

	@Override
	public void after(RepeatContext context, RepeatStatus result) {
		for (RepeatListener listener : listeners) {
			listener.after(context, result);
		}
	}

	@Override
	public void before(RepeatContext context) {
		for (RepeatListener listener : listeners) {
			listener.before(context);
		}
	}

	@Override
	public void close(RepeatContext context) {
		for (RepeatListener listener : listeners) {
			listener.close(context);
		}
	}

	@Override
	public void onError(RepeatContext context, Throwable e) {
		for (RepeatListener listener : listeners) {
			listener.onError(context, e);
		}
	}

	@Override
	public void open(RepeatContext context) {
		for (RepeatListener listener : listeners) {
			listener.open(context);
		}
	}

}
