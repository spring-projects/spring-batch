/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.person.internal;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.samples.domain.person.Person;

public class PersonWriter implements ItemWriter<Person> {

	private static final Log log = LogFactory.getLog(PersonWriter.class);

	@Override
	public void write(Chunk<? extends Person> data) {
		if (log.isDebugEnabled()) {
			log.debug("Processing: " + data);
		}
	}

}
