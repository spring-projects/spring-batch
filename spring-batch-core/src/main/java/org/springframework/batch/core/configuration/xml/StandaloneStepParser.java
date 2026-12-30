/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import org.springframework.batch.core.step.Step;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Element;

/**
 * Internal parser for the &lt;step/&gt; elements for a job. A step element references a
 * bean definition for a {@link Step}.
 *
 * @author Dave Syer
 * @author Thomas Risberg
 * @since 2.0
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class StandaloneStepParser extends AbstractStepParser {

	/**
	 * Parse the step and turn it into a list of transitions.
	 * @param element The &lt;step/gt; element to parse
	 * @param parserContext The parser context for the bean factory
	 * @return an {@link AbstractBeanDefinition} instance.
	 */
	public AbstractBeanDefinition parse(Element element, ParserContext parserContext) {
		return parseStep(element, parserContext, null);
	}

}
