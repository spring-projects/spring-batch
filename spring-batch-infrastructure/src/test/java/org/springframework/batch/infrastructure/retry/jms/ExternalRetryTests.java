/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.retry.jms;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.retry.RecoveryCallback;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.support.DefaultRetryState;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Disabled("Need to be refactored to remove usage of RepeatTemplate")
@SpringJUnitConfig(locations = "/org/springframework/batch/infrastructure/jms/jms-context.xml")
class ExternalRetryTests {

	@Autowired
	private JmsTemplate jmsTemplate;

	private RetryTemplate retryTemplate;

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
		provider = () -> {
			String text = (String) jmsTemplate.receiveAndConvert("queue");
			list.add(text);
			return text;
		};
		retryTemplate = new RetryTemplate();
	}

	private void assertInitialState() {
		int count = JdbcTestUtils.countRowsInTable(jdbcClient, "T_BARS");
		assertEquals(0, count);
	}

	private final List<String> list = new ArrayList<>();

	private final List<Object> recovered = new ArrayList<>();

	/*
	 * Message processing is successful on the second attempt but must receive the message
	 * again.
	 */
	@Test
	void testExternalRetrySuccessOnSecondAttempt() {

		assertInitialState();

		final ItemWriter<Object> writer = texts -> {

			for (Object text : texts) {

				jdbcClient.sql("INSERT into T_BARS (id,name,foo_date) values (?,?,null)")
					.params(list.size(), text)
					.update();
				if (list.size() == 1) {
					throw new RuntimeException("Rollback!");
				}

			}

		};

		Exception exception = assertThrows(Exception.class,
				() -> new TransactionTemplate(transactionManager).execute(status -> {
					try {
						final Object item = provider.read();
						RetryCallback<Object, Exception> callback = context -> {
							writer.write(Chunk.of(item));
							return null;
						};
						return retryTemplate.execute(callback, new DefaultRetryState(item));
					}
					catch (Exception e) {
						throw new RuntimeException(e.getMessage(), e);
					}
				}));
		assertEquals("Rollback!", exception.getMessage());

		// Client of retry template has to take care of rollback. This would
		// be a message listener container in the MDP case.

		new TransactionTemplate(transactionManager).execute(status -> {
			try {
				final String item = provider.read();
				RetryCallback<Object, Exception> callback = context -> {
					writer.write(Chunk.of(item));
					return null;
				};
				return retryTemplate.execute(callback, new DefaultRetryState(item));
			}
			catch (Exception e) {
				throw new RuntimeException(e.getMessage(), e);
			}
		});

		List<String> msgs = getMessages();

		// The database portion committed once...
		int count = JdbcTestUtils.countRowsInTable(jdbcClient, "T_BARS");
		assertEquals(1, count);

		// ... and so did the message session.
		assertEquals("[]", msgs.toString());
	}

	/*
	 * Message processing fails on both attempts.
	 */
	@Test
	void testExternalRetryWithRecovery() throws Exception {

		assertInitialState();

		final String item = provider.read();
		final RetryCallback<String, Exception> callback = context -> {
			jdbcClient.sql("INSERT into T_BARS (id,name,foo_date) values (?,?,null)")
				.params(list.size(), item)
				.update();
			throw new RuntimeException("Rollback!");
		};

		final RecoveryCallback<String> recoveryCallback = context -> {
			recovered.add(item);
			return item;
		};

		String result = "start";

		for (int i = 0; i < 4; i++) {
			try {
				result = new TransactionTemplate(transactionManager).execute(status -> {
					try {
						return retryTemplate.execute(callback, recoveryCallback, new DefaultRetryState(item));
					}
					catch (Exception e) {
						throw new RuntimeException(e.getMessage(), e);
					}
				});
			}
			catch (Exception e) {

				if (i < 3)
					assertEquals("Rollback!", e.getMessage());

				// Client of retry template has to take care of rollback. This
				// would
				// be a message listener container in the MDP case.

			}
		}

		// Last attempt should return last item.
		assertEquals("foo", result);

		List<String> msgs = getMessages();

		assertEquals(1, recovered.size());

		// The database portion committed once...
		int count = JdbcTestUtils.countRowsInTable(jdbcClient, "T_BARS");
		assertEquals(0, count);

		// ... and so did the message session.
		assertEquals("[]", msgs.toString());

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
