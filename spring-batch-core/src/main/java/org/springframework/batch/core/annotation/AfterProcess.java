/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.batch.core.listener.ItemProcessListener;
import org.springframework.batch.infrastructure.item.ItemProcessor;

/**
 * Marks a method to be called after an item is passed to an {@link ItemProcessor}.
 * {@code item} is the input item. {@code result} is the processed item. {@code result}
 * can be null if the {@code item} is filtered.<br>
 * <br>
 * Expected signature: void afterProcess(T item, S result)
 *
 * @author Lucas Ward, Jay Bryant
 * @since 2.0
 * @see ItemProcessListener
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface AfterProcess {

}
