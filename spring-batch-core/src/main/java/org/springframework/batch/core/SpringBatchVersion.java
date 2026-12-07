/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core;

/**
 * Class that exposes the Spring Batch version. Fetches the "Implementation-Version"
 * manifest attribute from the jar file.
 *
 * <p>
 * Note that some ClassLoaders do not expose the package metadata, hence this class might
 * not be able to determine the Spring Batch version in all environments.
 *
 * @author Mahmoud Ben Hassine
 * @since 5.0
 */
public final class SpringBatchVersion {

	/**
	 * The key to use in the execution context for batch version.
	 * @deprecated since 6.1, scheduled for removal in 7.0. Use
	 * {@link BatchConstants#BATCH_VERSION} instead.
	 */
	@Deprecated(since = "6.1", forRemoval = true)
	public static final String BATCH_VERSION_KEY = BatchConstants.BATCH_VERSION;

	private SpringBatchVersion() {
	}

	/**
	 * Return the full version string of the present Spring Batch codebase, or
	 * {@code "N/A"} if it cannot be determined.
	 * @see Package#getImplementationVersion()
	 */
	public static String getVersion() {
		Package pkg = SpringBatchVersion.class.getPackage();
		if (pkg != null && pkg.getImplementationVersion() != null) {
			return pkg.getImplementationVersion();
		}
		return "N/A";
	}

}