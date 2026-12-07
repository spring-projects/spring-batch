/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat;

/**
 * Callback interface for batch operations. Many simple processes will be able to use
 * off-the-shelf implementations of this interface, enabling the application developer to
 * concentrate on business logic.
 *
 * @see RepeatOperations
 * @author Dave Syer
 *
 */
public interface RepeatCallback {

	/**
	 * Implementations return true if they can continue processing - e.g. there is a data
	 * source that is not yet exhausted. Exceptions are not necessarily fatal - processing
	 * might continue depending on the Exception type and the implementation of the
	 * caller.
	 * @param context the current context passed in by the caller.
	 * @return an {@link RepeatStatus} which is continuable if there is (or may be) more
	 * data to process.
	 * @throws Exception if there is a problem with the processing.
	 */
	RepeatStatus doInIteration(RepeatContext context) throws Exception;

}
