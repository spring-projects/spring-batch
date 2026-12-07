/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

/**
 * Callback interface for handling a line from file. Useful e.g. for header processing.
 *
 * @author Robert Kasanicky
 */
public interface LineCallbackHandler {

	void handleLine(String line);

}
