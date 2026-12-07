/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.support;

import java.util.LinkedList;
import java.util.List;

import org.springframework.aop.support.AopUtils;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * An {@link ItemReader} that pulls data from a list. Useful for testing.
 *
 * <p>
 * This reader is <b>not</b> thread-safe.
 * </p>
 *
 * @author Dave Syer
 * @author jojoldu
 * @author Mahmoud Ben Hassine
 *
 */
public class ListItemReader<T> implements ItemReader<T> {

	private final List<T> list;

	public ListItemReader(List<T> list) {
		// If it is a proxy we assume it knows how to deal with its own state.
		// (It's probably transaction aware.)
		if (AopUtils.isAopProxy(list)) {
			this.list = list;
		}
		else {
			this.list = new LinkedList<>(list);
		}
	}

	@Override
	public @Nullable T read() {
		if (!list.isEmpty()) {
			return list.remove(0);
		}
		return null;
	}

}
