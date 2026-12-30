/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item;

/**
 * <p>
 * Basic interface for generic output operations. Class implementing this interface will
 * be responsible for serializing objects as necessary. Generally, it is responsibility of
 * implementing class to decide which technology to use for mapping and how it should be
 * configured.
 * </p>
 *
 * <p>
 * The write method is responsible for making sure that any internal buffers are flushed.
 * If a transaction is active it will also usually be necessary to discard the output on a
 * subsequent rollback. The resource to which the writer is sending data should normally
 * be able to handle this itself.
 * </p>
 *
 * @author Dave Syer
 * @author Lucas Ward
 * @author Taeik Lim
 * @author Mahmoud Ben Hassine
 */
@FunctionalInterface
public interface ItemWriter<T> {

	/**
	 * Process the supplied data element. Will not be called with any null items in normal
	 * operation but might be called with an empty chunk, for example when all items have
	 * been filtered by an {@link ItemProcessor} or skipped by the fault-tolerant step
	 * processing. Implementations are expected to handle empty chunks gracefully.
	 * @param chunk of items to be written. Never {@code null} but may be empty.
	 * @throws Exception if there are errors. The framework will catch the exception and
	 * convert or rethrow it as appropriate.
	 */
	void write(Chunk<? extends T> chunk) throws Exception;

}
