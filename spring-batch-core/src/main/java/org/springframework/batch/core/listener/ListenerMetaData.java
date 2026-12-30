/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.lang.annotation.Annotation;

/**
 * A common interface for listener meta data enumerations.
 * 
 * @author Dan Garrette
 * @author Mahmoud Ben Hassine
 * @since 2.0
 * @see JobListenerMetaData
 * @see StepListenerMetaData
 */
public interface ListenerMetaData {

	String getMethodName();

	Class<? extends Annotation> getAnnotation();

	Class<?> getListenerInterface();

	String getPropertyName();

	Class<?>[] getParamTypes();

}
