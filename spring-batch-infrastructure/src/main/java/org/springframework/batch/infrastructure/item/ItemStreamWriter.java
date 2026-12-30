/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item;

/**
 * Convenience interface that combines {@link ItemStream} and {@link ItemWriter} .
 *
 * @author Dave Syer
 *
 */
public interface ItemStreamWriter<T> extends ItemStream, ItemWriter<T> {

}
