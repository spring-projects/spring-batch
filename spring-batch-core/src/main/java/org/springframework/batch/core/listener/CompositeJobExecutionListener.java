/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.util.Iterator;
import java.util.List;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.core.Ordered;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class CompositeJobExecutionListener implements JobExecutionListener {

	private final OrderedComposite<JobExecutionListener> listeners = new OrderedComposite<>();

	/**
	 * Public setter for the listeners.
	 * @param listeners list of {@link JobExecutionListener}s to be called when job
	 * execution events occur.
	 */
	public void setListeners(List<? extends JobExecutionListener> listeners) {
		this.listeners.setItems(listeners);
	}

	/**
	 * Register additional listener.
	 * @param jobExecutionListener instance {@link JobExecutionListener} to be registered.
	 */
	public void register(JobExecutionListener jobExecutionListener) {
		listeners.add(jobExecutionListener);
	}

	/**
	 * Call the registered listeners in reverse order, respecting and prioritising those
	 * that implement {@link Ordered}.
	 * @see JobExecutionListener#afterJob(JobExecution)
	 */
	@Override
	public void afterJob(JobExecution jobExecution) {
		for (Iterator<JobExecutionListener> iterator = listeners.reverse(); iterator.hasNext();) {
			JobExecutionListener listener = iterator.next();
			listener.afterJob(jobExecution);
		}
	}

	/**
	 * Call the registered listeners in order, respecting and prioritising those that
	 * implement {@link Ordered}.
	 * @see JobExecutionListener#beforeJob(JobExecution)
	 */
	@Override
	public void beforeJob(JobExecution jobExecution) {
		for (Iterator<JobExecutionListener> iterator = listeners.iterator(); iterator.hasNext();) {
			JobExecutionListener listener = iterator.next();
			listener.beforeJob(jobExecution);
		}
	}

}
