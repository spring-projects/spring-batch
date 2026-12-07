/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file;

import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.LineTokenizer;

/**
 * Interface for mapping lines (strings) to domain objects typically used to map lines
 * read from a file to domain objects on a per line basis. Implementations of this
 * interface perform the actual work of parsing a line without having to deal with how the
 * line was obtained.
 *
 * @author Robert Kasanicky
 * @param <T> type of the domain object
 * @see FieldSetMapper
 * @see LineTokenizer
 * @since 2.0
 */
public interface LineMapper<T> {

	/**
	 * Implementations must implement this method to map the provided line to the
	 * parameter type T. The line number represents the number of lines into a file the
	 * current line resides.
	 * @param line to be mapped
	 * @param lineNumber of the current line
	 * @return mapped object of type T
	 * @throws Exception if error occurred while parsing.
	 */
	T mapLine(String line, int lineNumber) throws Exception;

}
