/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.config.xml;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.integration.config.xml.AbstractIntegrationNamespaceHandler;

/**
 * The namespace handler for the Spring Batch Integration namespace.
 *
 * @author Gunnar Hillert
 * @author Chris Schaefer
 * @author Mahmoud Ben Hassine
 * @since 1.3
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class BatchIntegrationNamespaceHandler extends AbstractIntegrationNamespaceHandler {

	private static final Log LOGGER = LogFactory.getLog(BatchIntegrationNamespaceHandler.class);

	@Override
	public void init() {
		LOGGER.info(
				"DEPRECATION NOTE: The batch XML namespace is deprecated as of Spring Batch 6.0 and will be removed in version 7.0.");
		this.registerBeanDefinitionParser("job-launching-gateway", new JobLaunchingGatewayParser());
		RemoteChunkingManagerParser remoteChunkingManagerParser = new RemoteChunkingManagerParser();
		this.registerBeanDefinitionParser("remote-chunking-manager", remoteChunkingManagerParser);
		RemoteChunkingWorkerParser remoteChunkingWorkerParser = new RemoteChunkingWorkerParser();
		this.registerBeanDefinitionParser("remote-chunking-worker", remoteChunkingWorkerParser);
	}

}
