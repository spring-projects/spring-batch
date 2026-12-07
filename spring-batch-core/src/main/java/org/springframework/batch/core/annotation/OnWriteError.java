/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.batch.core.listener.ItemWriteListener;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Marks a method to be called if an exception is thrown by an {@link ItemWriter}. Note
 * that this annotation takes a {@link Chunk} because Spring Batch generally processes a
 * group of items (for the sake of efficiency).<br>
 * <br>
 * Expected signature: void onWriteError({@link Exception} exception, {@link Chunk}&lt;?
 * extends S&gt; items)
 *
 * @author Lucas Ward
 * @author Mahmoud Ben Hassine
 * @since 2.0
 * @see ItemWriteListener
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface OnWriteError {

}
