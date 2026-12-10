/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.retry.jms;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.repeat.policy.SimpleCompletionPolicy;
import org.springframework.batch.infrastructure.repeat.support.RepeatSynchronizationManager;
import org.springframework.batch.infrastructure.repeat.support.RepeatTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.retry.RecoveryCallback;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.DefaultRetryState;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Disabled("Need to be refactored to remove usage of RepeatTemplate")
@SpringJUnitConfig(locations = "/org/springframework/batch/infrastructure/jms/jms-context.xml")
class ExternalRetryInBatchTests {

	@Autowired
	private JmsTemplate jmsTemplate;

	private RetryTemplate retryTemplate;

	@Autowired
	private RepeatTemplate repeatTemplate;

	private ItemReader<String> provider;

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@BeforeEach
	void onSetUp() {
		getMessages(); // drain queue
		JdbcTestUtils.deleteFromTables(jdbcClient, "T_BARS");
		jmsTemplate.convertAndSend("queue", "foo");
		jmsTemplate.convertAndSend("queue", "bar");
		provider = () -> {
			String text = (String) jmsTemplate.receiveAndConvert("queue");
			list.add(text);
			return text;
		};
		retryTemplate = new RetryTemplate();
	}

	@AfterEach
	void onTearDown() {
		getMessages(); // drain queue
		JdbcTestUtils.deleteFromTables(jdbcClient, "T_BARS");
	}

	private void assertInitialState() {
		int count = JdbcTestUtils.countRowsInTable(jdbcClient, "T_BARS");
		assertEquals(0, count);
	}

	private final List<String> list = new ArrayList<>();

	private final List<String> recovered = new ArrayList<>();

	@Test
	void testExternalRetryRecoveryInBatch() {
		assertInitialState();

		retryTemplate.setRetryPolicy(new SimpleRetryPolicy(1,
				Collections.<Class<? extends Throwable>, Boolean>singletonMap(Exception.class, true)));

		repeatTemplate.setCompletionPolicy(new SimpleCompletionPolicy(2));

		// In a real container this could be an outer retry loop with an
		// *internal* retry policy.
		for (int i = 0; i < 4; i++) {
			try {
				new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
					try {

						repeatTemplate.iterate(context -> {

							final String item = provider.read();

							if (item == null) {
								return RepeatStatus.FINISHED;
							}

							RetryCallback<String, Exception> callback = context12 -> {
								// No need for transaction here: the whole
								// batch will roll
								// back. When it comes back for recovery this
								// code is not
								// executed...
								jdbcClient.sql("INSERT into T_BARS (id,name,foo_date) values (?,?,null)")
									.params(list.size(), item)
									.update();
								throw new RuntimeException("Rollback!");
							};

							RecoveryCallback<String> recoveryCallback = context1 -> {
								// aggressive commit on a recovery
								RepeatSynchronizationManager.setCompleteOnly();
								recovered.add(item);
								return item;
							};

							retryTemplate.execute(callback, recoveryCallback, new DefaultRetryState(item));

							return RepeatStatus.CONTINUABLE;

						});
						return null;

					}
					catch (Exception e) {
						throw new RuntimeException(e.getMessage(), e);
					}
				});
			}
			catch (Exception e) {

				if (i == 0 || i == 2) {
					assertEquals("Rollback!", e.getMessage());
				}
				else {
					throw e;
				}

			}
		}

		List<String> msgs = getMessages();

		assertEquals(2, recovered.size());

		// The database portion committed once...
		int count = JdbcTestUtils.countRowsInTable(jdbcClient, "T_BARS");
		assertEquals(0, count);

		// ... and so did the message session.
		// Both messages were failed and recovered after last retry attempt:
		assertEquals("[]", msgs.toString());
		assertEquals("[foo, bar]", recovered.toString());

	}

	private List<String> getMessages() {
		String next = "";
		List<String> msgs = new ArrayList<>();
		while (next != null) {
			next = (String) jmsTemplate.receiveAndConvert("queue");
			if (next != null)
				msgs.add(next);
		}
		return msgs;
	}

}
