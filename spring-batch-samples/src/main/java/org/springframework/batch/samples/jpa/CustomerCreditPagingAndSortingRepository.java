/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.jpa;

import java.math.BigDecimal;

import org.springframework.batch.samples.domain.trade.CustomerCredit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface CustomerCreditPagingAndSortingRepository extends PagingAndSortingRepository<CustomerCredit, Long> {

	Slice<CustomerCredit> findByCreditGreaterThan(BigDecimal credit, Pageable request);

}
