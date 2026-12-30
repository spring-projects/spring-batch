/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.step.tasklet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for the constructor of {@link SystemCommandTasklet}.
 *
 * @author Mahmoud Ben Hassine
 */
class SystemCommandTaskletTests {

	@Test
	void testCommandIsRequired() {
		assertThrows(IllegalArgumentException.class, () -> new SystemCommandTasklet(new String[0]));
		assertThrows(IllegalArgumentException.class, () -> new SystemCommandTasklet((String[]) null));
		assertThrows(IllegalArgumentException.class, () -> new SystemCommandTasklet(" "));
	}

	@Test
	void testTimeoutIsStillRequired() {
		SystemCommandTasklet tasklet = new SystemCommandTasklet("java", "-version");

		assertThrows(IllegalStateException.class, tasklet::afterPropertiesSet);
	}

	@Test
	void testTaskletCreatedWithTheConstructorIsValid() {
		SystemCommandTasklet tasklet = new SystemCommandTasklet("java", "-version");
		tasklet.setTimeout(1000);

		assertDoesNotThrow(tasklet::afterPropertiesSet);
	}

}
