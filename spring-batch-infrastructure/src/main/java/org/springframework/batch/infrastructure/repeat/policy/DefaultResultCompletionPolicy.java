/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.policy;

import org.springframework.batch.infrastructure.repeat.CompletionPolicy;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.RepeatContext;

/**
 * Very simple {@link CompletionPolicy} that bases its decision on the result of a batch
 * operation. If the result is null or not continuable according to the
 * {@link RepeatStatus} the batch is complete, otherwise not.
 *
 * @author Dave Syer
 *
 */
public class DefaultResultCompletionPolicy extends CompletionPolicySupport {

	/**
	 * True if the result is null, or a {@link RepeatStatus} indicating completion.
	 *
	 * @see CompletionPolicy#isComplete(RepeatContext, RepeatStatus)
	 */
	@Override
	public boolean isComplete(RepeatContext context, RepeatStatus result) {
		return (result == null || !result.isContinuable());
	}

	/**
	 * Always false.
	 *
	 * @see CompletionPolicy#isComplete(RepeatContext)
	 */
	@Override
	public boolean isComplete(RepeatContext context) {
		return false;
	}

}
