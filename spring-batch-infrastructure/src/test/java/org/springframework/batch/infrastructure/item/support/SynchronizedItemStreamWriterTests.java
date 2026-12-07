/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.support;

/**
 * @author Dimitrios Liapis
 *
 */
class SynchronizedItemStreamWriterTests extends AbstractSynchronizedItemStreamWriterTests {

	@Override
	protected SynchronizedItemStreamWriter<Object> createNewSynchronizedItemStreamWriter() {
		return new SynchronizedItemStreamWriter<>(delegate);
	}

}
