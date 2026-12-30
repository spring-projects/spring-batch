/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.core.timeout;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemProcessor;

public class SleepingItemProcessor<I> implements ItemProcessor<I, I> {

	private long millisToSleep;

	@Override
	public @Nullable I process(I item) throws Exception {
		Thread.sleep(millisToSleep);
		return item;
	}

	public void setMillisToSleep(long millisToSleep) {
		this.millisToSleep = millisToSleep;
	}

}
