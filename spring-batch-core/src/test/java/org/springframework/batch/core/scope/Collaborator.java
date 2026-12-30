/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.scope;

import java.util.List;

public interface Collaborator {

	String getName();

	Collaborator getParent();

	List<String> getList();

}