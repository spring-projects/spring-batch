/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.job.flow;

import java.util.Collection;

/**
 * Convenient interface for components that contain nested flows.
 *
 * @author Dave Syer
 *
 */
public interface FlowHolder {

	Collection<Flow> getFlows();

}
