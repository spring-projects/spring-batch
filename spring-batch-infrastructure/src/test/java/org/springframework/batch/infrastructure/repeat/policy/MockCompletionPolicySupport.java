/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.policy;

import org.springframework.batch.infrastructure.repeat.RepeatContext;

public class MockCompletionPolicySupport extends CompletionPolicySupport {

	@Override
	public boolean isComplete(RepeatContext context) {
		return false;
	}

}
