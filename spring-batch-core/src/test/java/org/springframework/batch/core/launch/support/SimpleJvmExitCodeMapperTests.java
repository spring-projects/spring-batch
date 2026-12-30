/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.core.launch.support;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimpleJvmExitCodeMapperTests {

	private SimpleJvmExitCodeMapper ecm;

	private SimpleJvmExitCodeMapper ecm2;

	@BeforeEach
	void setUp() {
		ecm = new SimpleJvmExitCodeMapper();
		Map<String, Integer> ecmMap = new HashMap<>();
		ecmMap.put("MY_CUSTOM_CODE", 3);
		ecm.setMapping(ecmMap);

		ecm2 = new SimpleJvmExitCodeMapper();
		Map<String, Integer> ecm2Map = new HashMap<>();
		ecm2Map.put(ExitStatus.COMPLETED.getExitCode(), -1);
		ecm2Map.put(ExitStatus.FAILED.getExitCode(), -2);
		ecm2Map.put(ExitCodeMapper.JOB_NOT_PROVIDED, -3);
		ecm2Map.put(ExitCodeMapper.NO_SUCH_JOB, -3);
		ecm2.setMapping(ecm2Map);
	}

	@Test
	void testGetExitCodeWithPredefinedCodes() {
		assertEquals(ecm.intValue(ExitStatus.COMPLETED.getExitCode()), ExitCodeMapper.JVM_EXITCODE_COMPLETED);
		assertEquals(ecm.intValue(ExitStatus.FAILED.getExitCode()), ExitCodeMapper.JVM_EXITCODE_GENERIC_ERROR);
		assertEquals(ecm.intValue(ExitCodeMapper.JOB_NOT_PROVIDED), ExitCodeMapper.JVM_EXITCODE_JOB_ERROR);
		assertEquals(ecm.intValue(ExitCodeMapper.NO_SUCH_JOB), ExitCodeMapper.JVM_EXITCODE_JOB_ERROR);
	}

	@Test
	void testGetExitCodeWithPredefinedCodesOverridden() {
		assertEquals(ecm2.intValue(ExitStatus.COMPLETED.getExitCode()), -1);
		assertEquals(ecm2.intValue(ExitStatus.FAILED.getExitCode()), -2);
		assertEquals(ecm2.intValue(ExitCodeMapper.JOB_NOT_PROVIDED), -3);
		assertEquals(ecm2.intValue(ExitCodeMapper.NO_SUCH_JOB), -3);
	}

	@Test
	void testGetExitCodeWithCustomCode() {
		assertEquals(ecm.intValue("MY_CUSTOM_CODE"), 3);
	}

	@Test
	void testGetExitCodeWithDefaultCode() {
		assertEquals(ecm.intValue("UNDEFINED_CUSTOM_CODE"), ExitCodeMapper.JVM_EXITCODE_GENERIC_ERROR);
	}

}
