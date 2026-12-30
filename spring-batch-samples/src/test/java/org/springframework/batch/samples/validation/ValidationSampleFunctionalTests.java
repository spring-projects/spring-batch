/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.samples.validation;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.infrastructure.item.support.ListItemWriter;
import org.springframework.batch.samples.validation.domain.Person;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mahmoud Ben Hassine
 * @author Glenn Renfro
 */
@SpringJUnitConfig(classes = { ValidationSampleConfiguration.class })
class ValidationSampleFunctionalTests {

	@Autowired
	private Job job;

	@Autowired
	private JobOperator jobOperator;

	@Autowired
	private ListItemWriter<Person> listItemWriter;

	@Test
	void testItemValidation() throws Exception {
		// given
		JobParameters jobParameters = new JobParameters();

		// when
		JobExecution jobExecution = this.jobOperator.start(this.job, jobParameters);

		// then
		assertEquals(ExitStatus.COMPLETED.getExitCode(), jobExecution.getExitStatus().getExitCode());
		List<? extends Person> writtenItems = this.listItemWriter.getWrittenItems();
		assertEquals(1, writtenItems.size());
		assertEquals("foo", writtenItems.get(0).getName());
	}

}
