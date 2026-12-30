/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.beans.factory.xml.NamespaceHandler;
import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 *
 */
@Deprecated(since = "6.0", forRemoval = true)
public class CoreNamespaceHandler extends NamespaceHandlerSupport {

	private static final Log LOGGER = LogFactory.getLog(CoreNamespaceHandler.class);

	/**
	 * @see NamespaceHandler#init()
	 */
	@Override
	public void init() {
		LOGGER.info(
				"DEPRECATION NOTE: The batch XML namespace is deprecated as of Spring Batch 6.0 and will be removed in version 7.0.");
		this.registerBeanDefinitionParser("job", new JobParser());
		this.registerBeanDefinitionParser("flow", new TopLevelFlowParser());
		this.registerBeanDefinitionParser("step", new TopLevelStepParser());
		this.registerBeanDefinitionParser("job-repository", new JobRepositoryParser());
		this.registerBeanDefinitionParser("job-listener", new TopLevelJobListenerParser());
		this.registerBeanDefinitionParser("step-listener", new TopLevelStepListenerParser());
	}

}
