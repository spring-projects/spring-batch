/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.repository.dao.jdbc;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.batch.core.job.JobKeyGenerator;
import org.springframework.batch.core.repository.dao.JobInstanceDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.util.ReflectionTestUtils;

@SpringJUnitConfig(locations = "sql-dao-custom-key-generator-test.xml")
public class JdbcJobInstanceDaoCustomTests {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private JobInstanceDao jobInstanceDao;

	@Test
	public void testCustomJobKeyGeneratorIsWired() {
		Object jobKeyGenerator = applicationContext.getBean("jobKeyGenerator");

		Assertions.assertTrue(jobKeyGenerator != null);
		Assertions.assertEquals(CustomJobKeyGenerator.class, jobKeyGenerator.getClass());
	}

	@Test
	public void testCustomJobKeyGeneratorIsUsed() {
		JobKeyGenerator jobKeyGenerator = (JobKeyGenerator) ReflectionTestUtils.getField(jobInstanceDao,
				"jobKeyGenerator");
		Assertions.assertEquals(CustomJobKeyGenerator.class, jobKeyGenerator.getClass());
	}

}
