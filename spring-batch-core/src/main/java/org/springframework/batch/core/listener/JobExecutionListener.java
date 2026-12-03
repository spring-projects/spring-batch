/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.batch.core.listener;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;

/**
 * Provide callbacks at specific points in the lifecycle of a {@link Job}. Implementations
 * can be stateful if they are careful to either ensure thread safety or to use one
 * instance of a listener per job, assuming that job instances themselves are not used by
 * more than one thread.
 *
 * @author Dave Syer
 * @author Parikshit Dutta
 */
public interface JobExecutionListener {

	/**
	 * Callback before a job executes.
	 * @param jobExecution the current {@link JobExecution}
	 */
	default void beforeJob(JobExecution jobExecution) {
	}

	/**
	 * Callback after completion of a job. Called after both successful and failed
	 * executions. The job's {@link JobExecution#getStatus() status} has already been
	 * saved in the job repository and should not be changed in this callback.
	 * <p>
	 * Since the status and the end time of the job execution are saved before this
	 * callback is called, they are already visible to external observers (for example, a
	 * scheduler that queries the job repository) while this callback is running. This
	 * callback is an extension point called after the job has finished, not a part of the
	 * job: it should not alter the outcome of the job. It can, however, set a custom
	 * {@link JobExecution#setExitStatus exit status}, which is saved after this callback
	 * returns. Any processing on which the final status of the job depends (for example,
	 * the transfer of a report that must fail the job if it fails) should be done in a
	 * last step of the job instead.
	 * <p>
	 * To perform logic on a particular status, use
	 * {@code if (jobExecution.getStatus() == BatchStatus.X)}.
	 * @param jobExecution the current {@link JobExecution}
	 */
	default void afterJob(JobExecution jobExecution) {
	}

}
