/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.integration.retry;

/**
 * @author Dave Syer
 * 
 */
public interface Service {

	String process(String message);

}
