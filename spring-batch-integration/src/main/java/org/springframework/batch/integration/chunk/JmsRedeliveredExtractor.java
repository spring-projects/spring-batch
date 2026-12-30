/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.chunk;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.jms.support.JmsHeaders;

/**
 * @author Dave Syer
 *
 */
public class JmsRedeliveredExtractor {

	private static final Log logger = LogFactory.getLog(JmsRedeliveredExtractor.class);

	public ChunkResponse extract(ChunkResponse input, @Header(JmsHeaders.REDELIVERED) boolean redelivered) {
		if (logger.isDebugEnabled()) {
			logger.debug("Extracted redelivered flag for response, value=" + redelivered);
		}
		return new ChunkResponse(input, redelivered);
	}

}
