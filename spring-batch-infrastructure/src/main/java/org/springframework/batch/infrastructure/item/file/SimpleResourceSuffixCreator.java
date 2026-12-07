/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

/**
 * Trivial implementation of {@link ResourceSuffixCreator} that uses the index itself as
 * suffix, separated by dot.
 *
 * @author Robert Kasanicky
 */
public class SimpleResourceSuffixCreator implements ResourceSuffixCreator {

	@Override
	public String getSuffix(int index) {
		return "." + index;
	}

}
