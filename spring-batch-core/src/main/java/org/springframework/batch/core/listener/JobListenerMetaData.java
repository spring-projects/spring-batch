/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.listener;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;

import org.springframework.batch.core.job.JobExecution;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.annotation.BeforeJob;

/**
 * Enumeration for {@link JobExecutionListener} meta data, which ties together the names
 * of methods, their interfaces, annotation, and expected arguments.
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @since 2.0
 * @see JobListenerFactoryBean
 */
public enum JobListenerMetaData implements ListenerMetaData {

	BEFORE_JOB("beforeJob", "before-job-method", BeforeJob.class),
	AFTER_JOB("afterJob", "after-job-method", AfterJob.class);

	private final String methodName;

	private final String propertyName;

	private final Class<? extends Annotation> annotation;

	private static final Map<String, JobListenerMetaData> propertyMap;

	JobListenerMetaData(String methodName, String propertyName, Class<? extends Annotation> annotation) {
		this.methodName = methodName;
		this.propertyName = propertyName;
		this.annotation = annotation;
	}

	static {
		propertyMap = new HashMap<>();
		for (JobListenerMetaData metaData : values()) {
			propertyMap.put(metaData.getPropertyName(), metaData);
		}
	}

	@Override
	public String getMethodName() {
		return methodName;
	}

	@Override
	public Class<? extends Annotation> getAnnotation() {
		return annotation;
	}

	@Override
	public Class<?> getListenerInterface() {
		return JobExecutionListener.class;
	}

	@Override
	public String getPropertyName() {
		return propertyName;
	}

	@Override
	public Class<?>[] getParamTypes() {
		return new Class<?>[] { JobExecution.class };
	}

	/**
	 * Return the relevant meta data for the provided property name.
	 * @param propertyName name of the property to retrieve.
	 * @return meta data with supplied property name, {@code null} if none exists.
	 */
	public static @Nullable JobListenerMetaData fromPropertyName(String propertyName) {
		return propertyMap.get(propertyName);
	}

}
