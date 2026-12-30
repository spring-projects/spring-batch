/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.test.context;

import java.util.List;

import org.springframework.test.context.ContextConfigurationAttributes;

import org.jspecify.annotations.Nullable;
import org.springframework.test.context.ContextCustomizer;
import org.springframework.test.context.ContextCustomizerFactory;
import org.springframework.test.context.TestContextAnnotationUtils;

/**
 * Factory for {@link BatchTestContextCustomizer}.
 *
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 * @since 4.1
 */
public class BatchTestContextCustomizerFactory implements ContextCustomizerFactory {

	@Override
	public @Nullable ContextCustomizer createContextCustomizer(Class<?> testClass,
			List<ContextConfigurationAttributes> configAttributes) {
		if (TestContextAnnotationUtils.hasAnnotation(testClass, SpringBatchTest.class)) {
			return new BatchTestContextCustomizer();
		}
		return null;
	}

}
