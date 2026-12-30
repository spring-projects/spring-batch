/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

import org.springframework.core.convert.converter.Converter;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;

/**
 * An implementation of {@link Converter} that uses SpEL to map a Value to a key
 *
 * @author David Turanski
 * @author Stefano Cordio
 * @author Mahmoud Ben Hassine
 * @since 2.2
 */
public class SpELItemKeyMapper<K, V> implements Converter<V, K> {

	private final Expression parsedExpression;

	public SpELItemKeyMapper(String keyExpression) {
		parsedExpression = new SpelExpressionParser().parseExpression(keyExpression);
	}

	@SuppressWarnings("unchecked")
	@Override
	public K convert(V item) {
		K key = (K) parsedExpression.getValue(item);
		if (key == null) {
			throw new IllegalArgumentException(
					"Derived Key is null for item = " + item + ". This item will be skipped.");
		}
		return key;
	}

}
