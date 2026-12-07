/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.callback;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.callback.NestedRepeatCallback;
import org.springframework.batch.infrastructure.repeat.support.RepeatTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class NestedRepeatCallbackTests {

	private int count = 0;

	@Test
	void testExecute() throws Exception {
		NestedRepeatCallback callback = new NestedRepeatCallback(new RepeatTemplate(), context -> {
			count++;
			return RepeatStatus.continueIf(count <= 1);
		});
		RepeatStatus result = callback.doInIteration(null);
		assertEquals(2, count);
		assertFalse(result.isContinuable()); // False because processing has finished
	}

}
