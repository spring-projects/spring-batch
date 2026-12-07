/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.support;

import org.jspecify.annotations.Nullable;

/**
 * A strategy interface for invoking a method. Typically used by adapters.
 *
 * @author Mark Fisher
 * @author Mahmoud Ben Hassine
 */
public interface MethodInvoker {

	@Nullable Object invokeMethod(@Nullable Object... args);

}
