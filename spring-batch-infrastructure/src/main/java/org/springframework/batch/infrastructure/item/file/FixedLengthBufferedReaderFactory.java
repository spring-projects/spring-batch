/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.infrastructure.item.file;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.jspecify.annotations.Nullable;

import org.springframework.core.io.Resource;
import org.springframework.util.Assert;

/**
 * A {@link BufferedReaderFactory} for fixed length files that have no line endings, such
 * as those produced by mainframe systems. Each call to {@link BufferedReader#readLine()}
 * returns the next record of a configured length. The reader does not look for line
 * endings, so a file that has them keeps the CR and LF inside its records.
 *
 * <p>
 * When the end of the file is reached in the middle of a record, the remaining characters
 * are returned as a shorter record. This allows a {@code LineTokenizer} to report the
 * problem with its usual error message.
 *
 * @author Daksh Khungla
 * @since 6.1.2
 * @see SimpleBinaryBufferedReaderFactory
 */
public class FixedLengthBufferedReaderFactory implements BufferedReaderFactory {

	private int recordLength;

	/**
	 * Set the number of characters in each record.
	 * @param recordLength the record length, must be greater than zero
	 */
	public void setRecordLength(int recordLength) {
		Assert.isTrue(recordLength > 0, "recordLength must be greater than 0");
		this.recordLength = recordLength;
	}

	@Override
	public BufferedReader create(Resource resource, String encoding) throws IOException {
		Assert.state(this.recordLength > 0, "A recordLength is required");
		return new FixedLengthBufferedReader(new InputStreamReader(resource.getInputStream(), encoding),
				this.recordLength);
	}

	/**
	 * A {@link BufferedReader} that returns records of a fixed length rather than lines
	 * terminated by a line ending.
	 */
	private static final class FixedLengthBufferedReader extends BufferedReader {

		private final int recordLength;

		private final Lock lock = new ReentrantLock();

		private FixedLengthBufferedReader(Reader in, int recordLength) {
			super(in);
			this.recordLength = recordLength;
		}

		@Override
		public @Nullable String readLine() throws IOException {

			this.lock.lock();
			try {

				char[] record = new char[this.recordLength];
				int count = 0;

				while (count < this.recordLength) {
					int read = read(record, count, this.recordLength - count);
					if (read == -1) {
						break;
					}
					count += read;
				}

				if (count == 0) {
					return null;
				}

				return new String(record, 0, count);

			}
			finally {
				this.lock.unlock();
			}

		}

	}

}
