/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job;

import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link AbstractJob}.
 */
class AbstractJobTests {

	private final AbstractJob job = new SimpleJob("job");

	@Test
	void testObservationRegistryIsNotSetByDefault() {
		assertNull(this.job.getObservationRegistry());
	}

	@Test
	void testObservationRegistryCanBeSet() {
		this.job.setObservationRegistry(ObservationRegistry.NOOP);

		assertSame(ObservationRegistry.NOOP, this.job.getObservationRegistry());
	}

	@Test
	void testObservationRegistryMustNotBeNull() {
		assertThrows(IllegalArgumentException.class, () -> this.job.setObservationRegistry(null));
	}

}
