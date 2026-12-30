/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.xml;

import org.springframework.batch.core.job.flow.support.DefaultStateTransitionComparator;
import org.springframework.beans.factory.config.RuntimeBeanReference;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.ParserContext;
import org.springframework.util.StringUtils;
import org.w3c.dom.Element;

/**
 * @author Dave Syer
 * @author Michael Minella
 * @deprecated since 6.0 in favor of Java configuration or plain XML bean definitions.
 * Scheduled for removal in 7.0.
 *
 */
@Deprecated(since = "6.0", forRemoval = true)
public class TopLevelFlowParser extends AbstractFlowParser {

	private static final String ABSTRACT_ATTR = "abstract";

	/**
	 * Parse the flow.
	 * @param element the top level element containing a flow definition
	 * @param parserContext the {@link ParserContext}
	 */
	@Override
	protected void doParse(Element element, ParserContext parserContext, BeanDefinitionBuilder builder) {
		CoreNamespaceUtils.autoregisterBeansForNamespace(parserContext, element);
		String flowName = element.getAttribute(ID_ATTR);
		builder.getRawBeanDefinition().setAttribute("flowName", flowName);
		builder.addPropertyValue("name", flowName);
		builder.addPropertyValue("stateTransitionComparator",
				new RuntimeBeanReference(DefaultStateTransitionComparator.STATE_TRANSITION_COMPARATOR));
		String abstractAttr = element.getAttribute(ABSTRACT_ATTR);
		if (StringUtils.hasText(abstractAttr)) {
			builder.setAbstract(abstractAttr.equals("true"));
		}
		super.doParse(element, parserContext, builder);
	}

}
