/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import org.springframework.core.io.Resource;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @since 2.1
 */
public class DefaultBufferedReaderFactory implements BufferedReaderFactory {

	@Override
	public BufferedReader create(Resource resource, String encoding) throws IOException {
		return new BufferedReader(new InputStreamReader(resource.getInputStream(), encoding));
	}

}
