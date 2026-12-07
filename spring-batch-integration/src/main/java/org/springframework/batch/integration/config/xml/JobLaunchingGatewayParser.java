/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.config.xml;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.integration.launch.JobLaunchingGateway;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.ParserContext;
import org.springframework.integration.config.xml.AbstractConsumerEndpointParser;
import org.springframework.integration.config.xml.IntegrationNamespaceUtils;
import org.springframework.util.StringUtils;
import org.w3c.dom.Element;

/**
 * The parser for the Job-Launching Gateway, which will instantiate a
 * {@link JobLaunchingGatewayParser}. If no {@link JobOperator} reference has been
 * provided, this parse will use the globally registered bean 'jobOperator'.
 *
 * @author Gunnar Hillert
 * @author Mahmoud Ben Hassine
 * @since 1.3
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 *
 */
@Deprecated(since = "6.0", forRemoval = true)
public class JobLaunchingGatewayParser extends AbstractConsumerEndpointParser {

	private static final Log logger = LogFactory.getLog(JobLaunchingGatewayParser.class);

	@Override
	protected String getInputChannelAttributeName() {
		return "request-channel";
	}

	@Override
	protected BeanDefinitionBuilder parseHandler(Element element, ParserContext parserContext) {

		final BeanDefinitionBuilder jobLaunchingGatewayBuilder = BeanDefinitionBuilder
			.genericBeanDefinition(JobLaunchingGateway.class);

		final String jobOperator = element.getAttribute("job-operator");

		if (StringUtils.hasText(jobOperator)) {
			jobLaunchingGatewayBuilder.addConstructorArgReference(jobOperator);
		}
		else {
			if (logger.isDebugEnabled()) {
				logger.debug("No jobOperator specified, using default 'jobOperator' reference instead.");
			}
			jobLaunchingGatewayBuilder.addConstructorArgReference("jobOperator");
		}

		IntegrationNamespaceUtils.setValueIfAttributeDefined(jobLaunchingGatewayBuilder, element, "reply-timeout",
				"sendTimeout");

		final String replyChannel = element.getAttribute("reply-channel");

		if (StringUtils.hasText(replyChannel)) {
			jobLaunchingGatewayBuilder.addPropertyReference("outputChannel", replyChannel);
		}

		return jobLaunchingGatewayBuilder;

	}

}
