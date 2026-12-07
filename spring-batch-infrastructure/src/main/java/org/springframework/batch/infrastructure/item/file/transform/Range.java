/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.file.transform;

import org.springframework.util.Assert;

/**
 * A class to represent ranges. A Range can have minimum/maximum values from interval
 * &lt;1,Integer.MAX_VALUE-1&gt; A Range can be unbounded at maximum side. This can be
 * specified by passing {@link Range#UPPER_BORDER_NOT_DEFINED}} as max value or using
 * constructor {@link #Range(int)}.
 *
 * @author peter.zozom
 */
public class Range {

	public final static int UPPER_BORDER_NOT_DEFINED = Integer.MAX_VALUE;

	final private int min;

	final private int max;

	public Range(int min) {
		this(min, UPPER_BORDER_NOT_DEFINED);
	}

	public Range(int min, int max) {
		checkMinMaxValues(min, max);
		this.min = min;
		this.max = max;
	}

	public int getMax() {
		return max;
	}

	public int getMin() {
		return min;
	}

	public boolean hasMaxValue() {
		return max != UPPER_BORDER_NOT_DEFINED;
	}

	@Override
	public String toString() {
		return hasMaxValue() ? min + "-" + max : String.valueOf(min);
	}

	private void checkMinMaxValues(int min, int max) {
		Assert.isTrue(min > 0, "Min value must be higher than zero");
		Assert.isTrue(min <= max, "Min value should be lower or equal to max value");
	}

}
