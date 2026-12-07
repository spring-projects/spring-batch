/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.support;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 *
 */
public class DummyItemWriter implements ItemWriter<Object> {

	@Override
	public void write(Chunk<?> items) throws Exception {
		// NO-OP
		Thread.sleep(500);
	}

}
