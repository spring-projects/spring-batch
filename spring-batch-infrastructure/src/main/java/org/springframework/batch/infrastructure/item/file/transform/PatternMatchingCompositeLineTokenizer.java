/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import java.util.Map;

import org.springframework.batch.infrastructure.support.PatternMatcher;

import org.springframework.util.Assert;

/**
 * A {@link LineTokenizer} implementation that stores a mapping of String patterns to
 * delegate {@link LineTokenizer}s. Each line tokenized will be checked to see if it
 * matches a pattern. If the line matches a key in the map of delegates, then the
 * corresponding delegate {@link LineTokenizer} will be used. Patterns are sorted starting
 * with the most specific, and the first match succeeds.
 *
 * @author Ben Hale
 * @author Dan Garrette
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 */
public class PatternMatchingCompositeLineTokenizer implements LineTokenizer {

	private PatternMatcher<LineTokenizer> tokenizers;

	/**
	 * Construct a {@link PatternMatchingCompositeLineTokenizer} with the provided map of
	 * tokenizers. The map must be non-empty.
	 * @param tokenizers the map of patterns to tokenizers
	 * @since 6.0
	 */
	public PatternMatchingCompositeLineTokenizer(Map<String, LineTokenizer> tokenizers) {
		Assert.isTrue(!tokenizers.isEmpty(), "The 'tokenizers' property must be non-empty");
		this.tokenizers = new PatternMatcher<>(tokenizers);
	}

	@Override
	public FieldSet tokenize(String line) {
		return tokenizers.match(line).tokenize(line);
	}

	public void setTokenizers(Map<String, LineTokenizer> tokenizers) {
		Assert.isTrue(!tokenizers.isEmpty(), "The 'tokenizers' property must be non-empty");
		this.tokenizers = new PatternMatcher<>(tokenizers);
	}

}
