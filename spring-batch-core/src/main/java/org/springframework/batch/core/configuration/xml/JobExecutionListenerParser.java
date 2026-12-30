/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.configuration.xml;

import org.springframework.batch.core.listener.AbstractListenerFactoryBean;
import org.springframework.batch.core.listener.JobListenerFactoryBean;
import org.springframework.batch.core.listener.JobListenerMetaData;
import org.springframework.batch.core.listener.ListenerMetaData;

/**
 * Parser for a step listener element. Builds a {@link JobListenerFactoryBean} by using
 * attributes from the configuration.
 *
 * @author Dan Garrette
 * @since 2.0
 * @see AbstractListenerParser
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class JobExecutionListenerParser extends AbstractListenerParser {

	@Override
	protected Class<? extends AbstractListenerFactoryBean<?>> getBeanClass() {
		return JobListenerFactoryBean.class;
	}

	@Override
	protected ListenerMetaData[] getMetaDataValues() {
		return JobListenerMetaData.values();
	}

}
