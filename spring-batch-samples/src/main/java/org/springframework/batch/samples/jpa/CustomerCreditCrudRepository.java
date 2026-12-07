/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.jpa;

import org.springframework.batch.samples.domain.trade.CustomerCredit;

import org.springframework.data.repository.CrudRepository;

public interface CustomerCreditCrudRepository extends CrudRepository<CustomerCredit, Long> {

}
