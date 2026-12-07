/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support;

import java.beans.PropertyEditor;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.PropertyEditorRegistrar;
import org.springframework.beans.PropertyEditorRegistry;
import org.springframework.beans.factory.config.CustomEditorConfigurer;
import org.springframework.util.ClassUtils;

/**
 * A re-usable {@link PropertyEditorRegistrar} that can be used wherever one needs to
 * register custom {@link PropertyEditor} instances with a {@link PropertyEditorRegistry}
 * (like a bean wrapper, or a type converter). It is <b>not</b> thread safe, but useful
 * where one is confident that binding or initialisation can only be single threaded (e.g
 * in a standalone application with no threads).
 *
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 */
public class DefaultPropertyEditorRegistrar implements PropertyEditorRegistrar {

	private final Map<Class<?>, PropertyEditor> customEditors = new HashMap<>();

	/**
	 * Register the custom editors with the given registry.
	 *
	 * @see org.springframework.beans.PropertyEditorRegistrar#registerCustomEditors(org.springframework.beans.PropertyEditorRegistry)
	 */
	@Override
	public void registerCustomEditors(PropertyEditorRegistry registry) {
		for (Entry<Class<?>, PropertyEditor> entry : customEditors.entrySet()) {
			registry.registerCustomEditor(entry.getKey(), entry.getValue());
		}
	}

	/**
	 * Specify the {@link PropertyEditor custom editors} to register.
	 * @param customEditors a map of Class to PropertyEditor (or class name to
	 * PropertyEditor).
	 * @see CustomEditorConfigurer#setCustomEditors(Map)
	 */
	public void setCustomEditors(Map<?, ? extends PropertyEditor> customEditors) {
		for (Entry<?, ? extends PropertyEditor> entry : customEditors.entrySet()) {
			Object key = entry.getKey();
			Class<?> requiredType;
			if (key instanceof Class<?>) {
				requiredType = (Class<?>) key;
			}
			else if (key instanceof String className) {
				requiredType = ClassUtils.resolveClassName(className, getClass().getClassLoader());
			}
			else {
				throw new IllegalArgumentException(
						"Invalid key [" + key + "] for custom editor: needs to be Class or String.");
			}
			PropertyEditor value = entry.getValue();
			this.customEditors.put(requiredType, value);
		}
	}

}
