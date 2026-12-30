/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file.transform;

/**
 * Factory interface for creating {@link FieldSet} instances.
 *
 * @author Dave Syer
 *
 */
public interface FieldSetFactory {

	/**
	 * Create a FieldSet with named tokens. The token values can then be retrieved either
	 * by name or by column number.
	 * @param values the token values
	 * @param names the names of the tokens
	 * @return an instance of {@link FieldSet}.
	 *
	 * @see DefaultFieldSet#readString(String)
	 */
	FieldSet create(String[] values, String[] names);

	/**
	 * Create a FieldSet with anonymous tokens. They can only be retrieved by column
	 * number.
	 * @param values the token values
	 * @return an instance of {@link FieldSet}.
	 *
	 * @see FieldSet#readString(int)
	 */
	FieldSet create(String[] values);

}
