/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Enum representing on of 3 possible actions on a customer update: Add, update, or delete
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 *
 */
public enum CustomerOperation {

	ADD('A'), UPDATE('U'), DELETE('D');

	private final char code;

	private static final Map<Character, CustomerOperation> CODE_MAP;

	CustomerOperation(char code) {
		this.code = code;
	}

	static {
		CODE_MAP = new HashMap<>();
		for (CustomerOperation operation : values()) {
			CODE_MAP.put(operation.getCode(), operation);
		}
	}

	public static @Nullable CustomerOperation fromCode(char code) {
		if (CODE_MAP.containsKey(code)) {
			return CODE_MAP.get(code);
		}
		else {
			throw new IllegalArgumentException("Invalid code: [" + code + "]");
		}
	}

	public char getCode() {
		return code;
	}

}
