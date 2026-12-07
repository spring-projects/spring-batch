/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.annotation;

import org.springframework.batch.core.listener.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method to be called after a chunk has failed and been marked for rollback.<br>
 * <br>
 * Expected signature: void afterFailedChunk(ChunkContext context)
 *
 * @author Michael Minella
 * @since 2.2
 * @see ChunkListener#afterChunkError(ChunkContext context)
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface AfterChunkError {

}
