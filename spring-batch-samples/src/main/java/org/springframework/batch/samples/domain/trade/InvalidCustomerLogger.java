/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.domain.trade;

/**
 * Interface for logging invalid customers. Customers may need to be logged because they
 * already existed when attempted to be added. Or a non existent customer was updated.
 *
 * @author Lucas Ward
 *
 */
public interface InvalidCustomerLogger {

	void log(CustomerUpdate customerUpdate);

}
