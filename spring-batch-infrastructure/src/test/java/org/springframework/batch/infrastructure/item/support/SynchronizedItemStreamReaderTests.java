/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

/**
 * @author Matthew Ouyang
 * @author Mahmoud Ben Hassine
 * @author Dimitrios Liapis
 *
 */
public class SynchronizedItemStreamReaderTests extends AbstractSynchronizedItemStreamReaderTests {

	@Override
	protected SynchronizedItemStreamReader<Object> createNewSynchronizedItemStreamReader() {
		return new SynchronizedItemStreamReader<>(delegate);
	}

}
