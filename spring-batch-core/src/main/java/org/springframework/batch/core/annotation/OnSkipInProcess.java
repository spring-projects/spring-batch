/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.ItemProcessor;

/**
 * Marks a method to be called when an item is skipped due to an exception thrown in the
 * {@link ItemProcessor}.<br>
 * <br>
 * Expected signature: void onSkipInProcess(T item, {@link Throwable} t)
 *
 * @author Lucas Ward
 * @since 2.0
 * @see SkipListener
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface OnSkipInProcess {

}
