/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import org.springframework.batch.core.step.Step;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.xml.AbstractBeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Element;

/**
 * Parser for the &lt;step/&gt; top level element in the Batch namespace. Sets up and
 * returns a bean definition for a {@link Step}.
 *
 * @author Thomas Risberg
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 *
 */
@Deprecated(since = "6.0", forRemoval = true)
public class TopLevelStepParser extends AbstractBeanDefinitionParser {

	private static final StandaloneStepParser stepParser = new StandaloneStepParser();

	@Override
	protected AbstractBeanDefinition parseInternal(Element element, ParserContext parserContext) {

		CoreNamespaceUtils.autoregisterBeansForNamespace(parserContext, parserContext.extractSource(element));

		return stepParser.parse(element, parserContext);

	}

}
