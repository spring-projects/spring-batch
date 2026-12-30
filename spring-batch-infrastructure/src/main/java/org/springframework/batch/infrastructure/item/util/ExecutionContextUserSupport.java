/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.util;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.util.Assert;

/**
 * Facilitates assigning names to objects persisting data in {@link ExecutionContext} and
 * generating keys for {@link ExecutionContext} based on the name.
 *
 * @author Robert Kasanicky
 * @author Mahmoud Ben Hassine
 * @author Stefano Cordio
 */
public class ExecutionContextUserSupport {

	private @Nullable String name;

	public ExecutionContextUserSupport() {
		super();
	}

	public ExecutionContextUserSupport(String name) {
		super();
		this.name = name;
	}

	/**
	 * @return name used to uniquely identify this instance's entries in shared context.
	 */
	public @Nullable String getName() {
		return this.name;
	}

	/**
	 * @param name unique name used to create execution context keys.
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Prefix the argument with {@link #getName()} to create a unique key that can be
	 * safely used to identify data stored in {@link ExecutionContext}.
	 * @param suffix {@link String} to be used to generate the key.
	 * @return the key that was generated based on the name and the suffix.
	 */
	public String getKey(String suffix) {
		Assert.hasText(name, "Name must be assigned for the sake of defining the execution context keys prefix.");
		return name + "." + suffix;
	}

}
