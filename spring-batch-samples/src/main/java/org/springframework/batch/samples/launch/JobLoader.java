/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.launch;

import java.util.Map;

/**
 * @author Dave Syer
 *
 */
public interface JobLoader {

	void loadResource(String path);

	Map<String, String> getConfigurations();

	Object getJobConfiguration(String path);

	Object getProperty(String path);

	void setProperty(String path, String value);

}
