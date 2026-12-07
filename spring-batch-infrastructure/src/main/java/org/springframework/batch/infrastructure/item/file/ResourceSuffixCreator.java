/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

/**
 * Strategy interface for translating resource index into unique filename suffix.
 *
 * @see MultiResourceItemWriter
 * @see SimpleResourceSuffixCreator
 * @author Robert Kasanicky
 */
public interface ResourceSuffixCreator {

	String getSuffix(int index);

}
