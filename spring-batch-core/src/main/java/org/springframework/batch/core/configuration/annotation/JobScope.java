/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.configuration.annotation;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * <p>
 * Convenient annotation for job-scoped beans that defaults the proxy mode, so that it
 * does not have to be specified explicitly on every bean definition. Use this on any
 * &#64;Bean that needs to inject &#64;Values from the job context, and any bean that
 * needs to share a lifecycle with a job execution (such as an JobExecutionListener). The
 * following listing shows an example:
 * </p>
 *
 * <pre class="code">
 * &#064;Bean
 * &#064;JobScope
 * protected Callable&lt;String&gt; value(@Value(&quot;#{jobExecution.jobInstance.jobName}&quot;)
 * final String value) {
 *     return new SimpleCallable(value);
 * }
 * </pre>
 *
 * <p>
 * Marking a &#64;Bean as &#64;JobScope is equivalent to marking it as
 * <code>&#64;Scope(value="job", proxyMode=TARGET_CLASS)</code>
 * </p>
 *
 * @author Michael Minella
 * @author Taeik Lim
 * @since 3.0.1
 *
 */
@Scope(value = "job", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface JobScope {

}
