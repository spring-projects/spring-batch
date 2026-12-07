/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.mapping;

import org.springframework.batch.infrastructure.item.file.LineMapper;

/**
 * Pass through {@link LineMapper} useful for passing the original {@link String} back
 * directly rather than a mapped object.
 *
 */
public class PassThroughLineMapper implements LineMapper<String> {

	@Override
	public String mapLine(String line, int lineNumber) throws Exception {
		return line;
	}

}
