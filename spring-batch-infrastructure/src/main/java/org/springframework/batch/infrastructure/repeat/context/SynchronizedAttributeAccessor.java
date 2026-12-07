/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.repeat.context;

import org.jspecify.annotations.Nullable;

import org.springframework.core.AttributeAccessor;
import org.springframework.core.AttributeAccessorSupport;

/**
 * An {@link AttributeAccessor} that synchronizes on a mutex (not this) before modifying
 * or accessing the underlying attributes.
 *
 * @author Dave Syer
 *
 */
public class SynchronizedAttributeAccessor implements AttributeAccessor {

	/**
	 * All methods are delegated to this support object.
	 */
	AttributeAccessorSupport support = new AttributeAccessorSupport() {
		/**
		 * Generated serial UID.
		 */
		private static final long serialVersionUID = -7664290016506582290L;

	};

	@Override
	public String[] attributeNames() {
		synchronized (support) {
			return support.attributeNames();
		}
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		AttributeAccessorSupport that;
		if (other instanceof SynchronizedAttributeAccessor synchronizedAttributeAccessor) {
			that = synchronizedAttributeAccessor.support;
		}
		else if (other instanceof AttributeAccessorSupport attributeAccessorSupport) {
			that = attributeAccessorSupport;
		}
		else {
			return false;
		}
		synchronized (support) {
			return support.equals(that);
		}
	}

	@Override
	public @Nullable Object getAttribute(String name) {
		synchronized (support) {
			return support.getAttribute(name);
		}
	}

	@Override
	public boolean hasAttribute(String name) {
		synchronized (support) {
			return support.hasAttribute(name);
		}
	}

	@Override
	public int hashCode() {
		return support.hashCode();
	}

	@Override
	public @Nullable Object removeAttribute(String name) {
		synchronized (support) {
			return support.removeAttribute(name);
		}
	}

	@Override
	public void setAttribute(String name, @Nullable Object value) {
		synchronized (support) {
			support.setAttribute(name, value);
		}
	}

	/**
	 * Additional support for atomic put if absent.
	 * @param name the key for the attribute name
	 * @param value the value of the attribute
	 * @return null if the attribute was not already set, the existing value otherwise.
	 */
	public @Nullable Object setAttributeIfAbsent(String name, Object value) {
		synchronized (support) {
			Object old = getAttribute(name);
			if (old != null) {
				return old;
			}
			setAttribute(name, value);
		}
		return null;
	}

	@Override
	public String toString() {
		StringBuilder buffer = new StringBuilder("SynchronizedAttributeAccessor: [");
		synchronized (support) {
			String[] names = attributeNames();
			for (int i = 0; i < names.length; i++) {
				String name = names[i];
				buffer.append(names[i]).append("=").append(getAttribute(name));
				if (i < names.length - 1) {
					buffer.append(", ");
				}
			}
			buffer.append("]");
			return buffer.toString();
		}
	}

}
