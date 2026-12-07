/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

class CallableTaskletAdapterTests {

	@Test
	public void testHandleWithConstructor() throws Exception {
		CallableTaskletAdapter adapter = new CallableTaskletAdapter(() -> RepeatStatus.FINISHED);
		assertEquals(RepeatStatus.FINISHED, adapter.execute(null, null));
	}

	@Test
	void testHandleWithSetter() throws Exception {
		CallableTaskletAdapter adapter = new CallableTaskletAdapter(() -> RepeatStatus.FINISHED);
		assertEquals(RepeatStatus.FINISHED, adapter.execute(null, null));
	}

}
