/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

/**
 * Interface that is used by framework to split string obtained typically from a file into
 * tokens.
 *
 * @author tomas.slanina
 * @author Mahmoud Ben Hassine
 *
 */
public interface LineTokenizer {

	/**
	 * Yields the tokens resulting from the splitting of the supplied <code>line</code>.
	 * @param line the line to be tokenized
	 * @return the resulting tokens
	 */
	FieldSet tokenize(String line);

}
