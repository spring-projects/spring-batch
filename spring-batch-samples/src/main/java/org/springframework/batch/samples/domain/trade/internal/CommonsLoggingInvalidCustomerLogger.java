/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade.internal;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.batch.core.launch.support.CommandLineJobRunner;
import org.springframework.batch.samples.domain.trade.CustomerUpdate;
import org.springframework.batch.samples.domain.trade.InvalidCustomerLogger;

/**
 * @author Lucas Ward
 *
 */
public class CommonsLoggingInvalidCustomerLogger implements InvalidCustomerLogger {

	protected static final Log LOG = LogFactory.getLog(CommandLineJobRunner.class);

	@Override
	public void log(CustomerUpdate customerUpdate) {
		LOG.error("invalid customer encountered: [ " + customerUpdate + "]");
	}

}
