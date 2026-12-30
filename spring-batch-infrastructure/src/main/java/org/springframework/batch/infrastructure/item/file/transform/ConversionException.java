/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

/**
 * @author Dave Syer
 * @author Mahmoud Ben Hassine
 * @deprecated as of 6.0, scheduled for removal in 6.2 or later.
 */
@Deprecated(since = "6.0", forRemoval = true)
public class ConversionException extends RuntimeException {

	/**
	 * @param msg the detail message.
	 */
	public ConversionException(String msg) {
		super(msg);
	}

}
