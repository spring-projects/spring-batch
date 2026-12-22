/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.support.transaction;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Dave Syer
 * @author Michael Minella
 * @author Will Schipp
 * @author Niels Ferguson
 * @author Mahmoud Ben Hassine
 *
 */
class TransactionAwareBufferedWriterTests {

	private FileChannel fileChannel;

	private TransactionAwareBufferedWriter writer;

	@BeforeEach
	void init() {
		fileChannel = mock();

		writer = new TransactionAwareBufferedWriter(fileChannel, () -> {
			try {
				ByteBuffer bb = ByteBuffer.wrap("c".getBytes());
				fileChannel.write(bb);
			}
			catch (IOException e) {
				throw new IllegalStateException(e);
			}
		});

		writer.setEncoding("UTF-8");
	}

	private final PlatformTransactionManager transactionManager = new ResourcelessTransactionManager();

	/**
	 * Test method for {@link TransactionAwareBufferedWriter#write(java.lang.String)} .
	 */
	@Test
	void testWriteOutsideTransaction() throws Exception {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		writer.write("foo");
		writer.flush();
		// Not closed yet

		String s = getStringFromByteBuffer(bb.getValue());

		assertEquals("foo", s);

		verify(fileChannel, never()).force(false);
	}

	@Test
	void testWriteOutsideTransactionForceSync() throws Exception {
		writer.setForceSync(true);
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		writer.write("foo");
		writer.flush();
		// Not closed yet

		String s = getStringFromByteBuffer(bb.getValue());

		assertEquals("foo", s);

		verify(fileChannel, times(1)).force(false);
	}

	@Test
	void testBufferSizeOutsideTransaction() throws Exception {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		writer.write("foo");

		assertEquals(0, writer.getBufferSize());
	}

	@Test
	void testCloseOutsideTransaction() throws Exception {
		ArgumentCaptor<ByteBuffer> byteBufferCaptor = ArgumentCaptor.forClass(ByteBuffer.class);

		when(fileChannel.write(byteBufferCaptor.capture()))
			.thenAnswer(invocation -> ((ByteBuffer) invocation.getArguments()[0]).remaining());

		writer.write("foo");
		writer.close();

		assertEquals("foo", getStringFromByteBuffer(byteBufferCaptor.getAllValues().get(0)));
		assertEquals("c", getStringFromByteBuffer(byteBufferCaptor.getAllValues().get(1)));
	}

	@Test
	void testFlushInTransaction() throws Exception {
		when(fileChannel.write(any(ByteBuffer.class))).thenReturn(3);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("foo");
				writer.flush();
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(3, writer.getBufferSize());
			return null;
		});

		verify(fileChannel, never()).force(false);
	}

	@Test
	void testFlushInTransactionForceSync() throws Exception {
		writer.setForceSync(true);
		when(fileChannel.write(any(ByteBuffer.class))).thenReturn(3);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("foo");
				writer.flush();
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(3, writer.getBufferSize());
			return null;
		});

		verify(fileChannel, times(1)).force(false);
	}

	@Test
	void testWriteWithCommit() throws Exception {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("foo");
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(3, writer.getBufferSize());
			return null;
		});

		assertEquals(0, writer.getBufferSize());
	}

	@Test
	void testBufferSizeInTransaction() throws Exception {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("foo");
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(3, writer.getBufferSize());
			return null;
		});

		assertEquals(0, writer.getBufferSize());
	}

	@Test
	// BATCH-1959
	void testBufferSizeInTransactionWithMultiByteCharacterUTF8() throws Exception {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(5);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("fóó");
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(5, writer.getBufferSize());
			return null;
		});

		assertEquals(0, writer.getBufferSize());
	}

	@Test
	// BATCH-1959
	void testBufferSizeInTransactionWithMultiByteCharacterUTF16BE() throws Exception {
		writer.setEncoding("UTF-16BE");

		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(6);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				writer.write("fóó");
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			assertEquals(6, writer.getBufferSize());
			return null;
		});

		assertEquals(0, writer.getBufferSize());
	}

	@Test
	void testWriteWithRollback() {
		Exception exception = assertThrows(RuntimeException.class,
				() -> new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
					try {
						writer.write("foo");
					}
					catch (IOException e) {
						throw new IllegalStateException("Unexpected IOException", e);
					}
					throw new RuntimeException("Planned failure");
				}));
		String message = exception.getMessage();
		assertEquals("Planned failure", message, "Wrong message:  " + message);
		assertEquals(0, writer.getBufferSize());
	}

	@Test
	void testCleanUpAfterRollback() throws Exception {
		testWriteWithRollback();
		testWriteWithCommit();
	}

	@Test
	void testExceptionOnFlush() {
		writer = new TransactionAwareBufferedWriter(fileChannel, () -> {
		});

		Exception exception = assertThrows(FlushFailedException.class,
				() -> new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
					try {
						writer.write("foo");
					}
					catch (IOException e) {
						throw new IllegalStateException("Unexpected IOException", e);
					}
					return null;
				}));
		assertEquals("Could not write to output buffer", exception.getMessage());
	}

	// BATCH-2018
	@Test
	void testResourceKeyCollision() throws Exception {
		final int limit = 5000;
		final TransactionAwareBufferedWriter[] writers = new TransactionAwareBufferedWriter[limit];
		final String[] results = new String[limit];
		for (int i = 0; i < limit; i++) {
			final int index = i;
			FileChannel fileChannel = mock();
			when(fileChannel.write(any(ByteBuffer.class))).thenAnswer(invocation -> {
				ByteBuffer buffer = (ByteBuffer) invocation.getArguments()[0];
				String val = new String(buffer.array(), StandardCharsets.UTF_8);
				if (results[index] == null) {
					results[index] = val;
				}
				else {
					results[index] += val;
				}
				return buffer.limit();
			});
			writers[i] = new TransactionAwareBufferedWriter(fileChannel, null);
		}

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {
			try {
				for (int i = 0; i < limit; i++) {
					writers[i].write(String.valueOf(i));
				}
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			return null;
		});

		for (int i = 0; i < limit; i++) {
			assertEquals(String.valueOf(i), results[i]);
		}
	}

	// BATCH-3745
	@Test
	void testWriteInTransactionWithOffset() throws IOException {
		ArgumentCaptor<ByteBuffer> bb = ArgumentCaptor.forClass(ByteBuffer.class);
		when(fileChannel.write(bb.capture())).thenReturn(3);

		new TransactionTemplate(transactionManager).execute((TransactionCallback<Void>) status -> {

			try {
				writer.write("hamburger", 4, 3);
			}
			catch (IOException e) {
				throw new IllegalStateException("Unexpected IOException", e);
			}
			return null;
		});

		String s = getStringFromByteBuffer(bb.getValue());

		assertEquals("urg", s);
	}

	// GH-1608
	@ParameterizedTest
	@ValueSource(strings = { "UTF-16", "x-UTF-16LE-BOM", "X-UTF-32BE-BOM", "X-UTF-32LE-BOM" })
	void testByteOrderMarkIsWrittenOnlyAtTheBeginning(String encoding, @TempDir Path directory) throws Exception {
		Path file = directory.resolve("output.txt");
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
			TransactionAwareBufferedWriter writer = new TransactionAwareBufferedWriter(channel, () -> {
			});
			writer.setEncoding(encoding);

			// the first chunk is rolled back, so nothing is written to the file
			assertThrows(IllegalStateException.class, () -> transactionTemplate.executeWithoutResult(status -> {
				write(writer, "rolled back");
				throw new IllegalStateException("Planned failure");
			}));
			assertEquals(0, channel.size());

			for (String chunk : new String[] { "foo", "bar" }) {
				long positionAfterCommit = transactionTemplate.execute(status -> {
					write(writer, chunk);
					return position(channel) + writer.getBufferSize();
				});
				assertEquals(channel.position(), positionAfterCommit);
			}
			// outside of a transaction
			writer.write("baz");
			writer.write("qux".toCharArray(), 0, 3);
		}

		assertArrayEquals("foobarbazqux".getBytes(encoding), Files.readAllBytes(file));
	}

	private static void write(TransactionAwareBufferedWriter writer, String text) {
		try {
			writer.write(text);
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static long position(FileChannel channel) {
		try {
			return channel.position();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private String getStringFromByteBuffer(ByteBuffer bb) {
		byte[] bytearr = new byte[bb.remaining()];
		bb.get(bytearr);
		return new String(bytearr);
	}

}
