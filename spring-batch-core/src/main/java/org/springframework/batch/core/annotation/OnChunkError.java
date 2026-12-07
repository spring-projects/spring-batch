/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.batch.core.listener.ChunkListener;
import org.springframework.batch.infrastructure.item.Chunk;

/**
 * Marks a method to be called after a chunk has failed. <br>
 * Expected signature: void onChunkError(Exception, Chunk)
 *
 * @author Mahmoud Ben Hassine
 * @since 6.0
 * @see ChunkListener#onChunkError(Exception, Chunk)
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface OnChunkError {

}
