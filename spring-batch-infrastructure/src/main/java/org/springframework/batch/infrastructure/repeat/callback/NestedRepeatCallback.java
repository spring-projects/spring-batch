/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.callback;

import org.springframework.batch.infrastructure.repeat.RepeatCallback;
import org.springframework.batch.infrastructure.repeat.RepeatContext;
import org.springframework.batch.infrastructure.repeat.RepeatOperations;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * Callback that delegates to another callback, via a {@link RepeatOperations} instance.
 * Useful when nesting or composing batches in one another, e.g. for breaking a batch down
 * into chunks.
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class NestedRepeatCallback implements RepeatCallback {

	private final RepeatOperations template;

	private final RepeatCallback callback;

	/**
	 * Constructor setting mandatory fields.
	 * @param template the {@link RepeatOperations} to use when calling the delegate
	 * callback
	 * @param callback the {@link RepeatCallback} delegate
	 */
	public NestedRepeatCallback(RepeatOperations template, RepeatCallback callback) {
		super();
		this.template = template;
		this.callback = callback;
	}

	/**
	 * Simply calls template.execute(callback). Clients can use this to repeat a batch
	 * process, or to break a process up into smaller chunks (e.g. to change the
	 * transaction boundaries).
	 *
	 * @see RepeatCallback#doInIteration(RepeatContext)
	 */
	@Override
	public RepeatStatus doInIteration(RepeatContext context) throws Exception {
		return template.iterate(callback);
	}

}
