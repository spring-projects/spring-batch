/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.kafka;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.support.AbstractItemStreamItemReader;
import org.springframework.util.Assert;

/**
 * <p>
 * An {@link ItemReader} implementation for Apache Kafka. Uses a {@link KafkaConsumer} to
 * read data from a given topic. Multiple partitions within the same topic can be assigned
 * to this reader.
 * </p>
 *
 * <p>
 * Since {@link KafkaConsumer} is not thread-safe, this reader is not thread-safe.
 * </p>
 *
 * <p>
 * <strong>Offsets.</strong> By default, a {@link KafkaConsumer} commits the offsets of
 * the records it has polled ({@code enable.auto.commit=true}), which can be ahead of the
 * records this reader has returned. To control the offsets stored in Kafka for the
 * consumer group through this reader (for example, to continue from them with
 * {@link #setPartitionOffsets(Map) an empty partition offsets map}), set
 * {@code enable.auto.commit=false} in the consumer properties. In that case, while
 * records from the current poll remain buffered, {@link #update(ExecutionContext)}
 * commits only the offsets following the records returned by this reader. Once all
 * records from the current poll have been returned, including after an empty poll, it
 * commits the consumer positions. If no record has been returned, no offsets are
 * committed before the reader has polled since it was opened.
 * </p>
 *
 * <p>
 * If an execution ends while records are still buffered and no offset has been committed
 * for a partition, the next execution uses {@code auto.offset.reset} for that partition.
 * With {@code auto.offset.reset=latest}, records arriving between executions can be
 * skipped for that partition.
 * </p>
 *
 * @author Mathieu Ouellet
 * @author Mahmoud Ben Hassine
 * @author Hyunwoo Jung
 * @author Cobi Eun
 * @since 4.2
 */
public class KafkaItemReader<K, V> extends AbstractItemStreamItemReader<V> {

	private static final String TOPIC_PARTITION_OFFSETS = "topic.partition.offsets";

	private static final String TOPIC_PARTITION_NEXT_OFFSETS = "topic.partition.next.offsets";

	private static final long DEFAULT_POLL_TIMEOUT = 30L;

	private final String topicName;

	private final List<TopicPartition> topicPartitions;

	private @Nullable Map<TopicPartition, Long> partitionOffsets;

	private @Nullable Map<TopicPartition, Long> configuredPartitionOffsets;

	private @Nullable KafkaConsumer<K, V> kafkaConsumer;

	private final Properties consumerProperties;

	private final Map<TopicPartition, OffsetAndMetadata> offsetsToCommit = new HashMap<>();

	private @Nullable Iterator<ConsumerRecord<K, V>> consumerRecords;

	private Duration pollTimeout = Duration.ofSeconds(DEFAULT_POLL_TIMEOUT);

	private boolean saveState = true;

	private boolean polledSinceOpen;

	/**
	 * Create a new {@link KafkaItemReader}.
	 * <p>
	 * <strong>{@code consumerProperties} must contain the following keys:
	 * 'bootstrap.servers', 'group.id', 'key.deserializer' and 'value.deserializer'
	 * </strong>
	 * </p>
	 * .
	 * @param consumerProperties properties of the consumer
	 * @param topicName name of the topic to read data from
	 * @param partitions list of partitions to read data from
	 */
	public KafkaItemReader(Properties consumerProperties, String topicName, Integer... partitions) {
		this(consumerProperties, topicName, Arrays.asList(partitions));
	}

	/**
	 * Create a new {@link KafkaItemReader}.
	 * <p>
	 * <strong>{@code consumerProperties} must contain the following keys:
	 * 'bootstrap.servers', 'group.id', 'key.deserializer' and 'value.deserializer'
	 * </strong>
	 * </p>
	 * .
	 * @param consumerProperties properties of the consumer
	 * @param topicName name of the topic to read data from
	 * @param partitions list of partitions to read data from
	 */
	public KafkaItemReader(Properties consumerProperties, String topicName, List<Integer> partitions) {
		Assert.notNull(consumerProperties, "Consumer properties must not be null");
		Assert.isTrue(consumerProperties.containsKey(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG),
				ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG + " property must be provided");
		Assert.isTrue(consumerProperties.containsKey(ConsumerConfig.GROUP_ID_CONFIG),
				ConsumerConfig.GROUP_ID_CONFIG + " property must be provided");
		Assert.isTrue(consumerProperties.containsKey(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG),
				ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG + " property must be provided");
		Assert.isTrue(consumerProperties.containsKey(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG),
				ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG + " property must be provided");
		this.consumerProperties = consumerProperties;
		Assert.hasLength(topicName, "Topic name must not be null or empty");
		this.topicName = topicName;
		Assert.isTrue(!partitions.isEmpty(), "At least one partition must be provided");
		this.topicPartitions = new ArrayList<>();
		for (Integer partition : partitions) {
			this.topicPartitions.add(new TopicPartition(topicName, partition));
		}
	}

	/**
	 * Set a timeout for the consumer topic polling duration. Default to 30 seconds.
	 * @param pollTimeout for the consumer poll operation
	 */
	public void setPollTimeout(Duration pollTimeout) {
		Assert.notNull(pollTimeout, "pollTimeout must not be null");
		Assert.isTrue(!pollTimeout.isZero(), "pollTimeout must not be zero");
		Assert.isTrue(!pollTimeout.isNegative(), "pollTimeout must not be negative");
		this.pollTimeout = pollTimeout;
	}

	/**
	 * Set the flag that determines whether to save internal data for
	 * {@link ExecutionContext}. Only switch this to false if you don't want to save any
	 * state from this stream, and you don't need it to be restartable. Always set it to
	 * false if the reader is being used in a concurrent environment.
	 * @param saveState flag value (default true).
	 */
	public void setSaveState(boolean saveState) {
		this.saveState = saveState;
	}

	/**
	 * The flag that determines whether to save internal state for restarts.
	 * @return true if the flag was set
	 */
	public boolean isSaveState() {
		return this.saveState;
	}

	/**
	 * Setter for partition offsets. This mapping tells the reader the offset to start
	 * reading from in each partition. This is optional, defaults to starting from offset
	 * 0 in each partition. Passing an empty map makes the reader start from the offset
	 * stored in Kafka for the consumer group ID. See the class-level documentation for
	 * automatic commit configuration.
	 *
	 * <p>
	 * <strong>In case of a restart, offsets stored in the execution context will take
	 * precedence.</strong>
	 * </p>
	 * @param partitionOffsets mapping of starting offset in each partition
	 */
	public void setPartitionOffsets(Map<TopicPartition, Long> partitionOffsets) {
		this.partitionOffsets = partitionOffsets;
		this.configuredPartitionOffsets = null;
	}

	@SuppressWarnings({ "unchecked", "DataFlowIssue" })
	@Override
	public void open(ExecutionContext executionContext) {
		this.offsetsToCommit.clear();
		this.polledSinceOpen = false;
		this.kafkaConsumer = new KafkaConsumer<>(this.consumerProperties);
		if (this.partitionOffsets == null) {
			this.partitionOffsets = new HashMap<>();
			for (TopicPartition topicPartition : this.topicPartitions) {
				this.partitionOffsets.put(topicPartition, 0L);
			}
		}
		if (this.configuredPartitionOffsets == null) {
			this.configuredPartitionOffsets = new HashMap<>(this.partitionOffsets);
		}
		if (this.saveState && executionContext.containsKey(TOPIC_PARTITION_NEXT_OFFSETS)) {
			Map<String, Long> offsets = (Map<String, Long>) executionContext.get(TOPIC_PARTITION_NEXT_OFFSETS);
			for (Map.Entry<String, Long> entry : offsets.entrySet()) {
				this.partitionOffsets.put(new TopicPartition(this.topicName, Integer.parseInt(entry.getKey())),
						entry.getValue());
			}
		}
		else if (this.saveState && executionContext.containsKey(TOPIC_PARTITION_OFFSETS)) {
			Map<String, Long> offsets = (Map<String, Long>) executionContext.get(TOPIC_PARTITION_OFFSETS);
			for (Map.Entry<String, Long> entry : offsets.entrySet()) {
				TopicPartition topicPartition = new TopicPartition(this.topicName, Integer.parseInt(entry.getKey()));
				boolean isStartOffset = entry.getValue().equals(this.configuredPartitionOffsets.get(topicPartition));
				this.partitionOffsets.put(topicPartition, isStartOffset ? entry.getValue() : entry.getValue() + 1);
			}
		}
		this.kafkaConsumer.assign(this.topicPartitions);
		this.partitionOffsets.forEach(this.kafkaConsumer::seek);
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public @Nullable V read() {
		if (this.consumerRecords == null || !this.consumerRecords.hasNext()) {
			this.consumerRecords = this.kafkaConsumer.poll(this.pollTimeout).iterator();
			this.polledSinceOpen = true;
		}
		if (this.consumerRecords.hasNext()) {
			ConsumerRecord<K, V> record = this.consumerRecords.next();
			TopicPartition topicPartition = new TopicPartition(record.topic(), record.partition());
			this.partitionOffsets.put(topicPartition, record.offset());
			this.offsetsToCommit.put(topicPartition,
					new OffsetAndMetadata(record.offset() + 1, record.leaderEpoch(), ""));
			return record.value();
		}
		else {
			return null;
		}
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public void update(ExecutionContext executionContext) {
		if (this.saveState) {
			Map<String, Long> offsets = new HashMap<>();
			Map<String, Long> nextOffsets = new HashMap<>();
			for (Map.Entry<TopicPartition, Long> entry : this.partitionOffsets.entrySet()) {
				String partition = String.valueOf(entry.getKey().partition());
				OffsetAndMetadata offsetToCommit = this.offsetsToCommit.get(entry.getKey());
				offsets.put(partition, entry.getValue());
				nextOffsets.put(partition, offsetToCommit != null ? offsetToCommit.offset() : entry.getValue());
			}
			executionContext.put(TOPIC_PARTITION_OFFSETS, offsets);
			executionContext.put(TOPIC_PARTITION_NEXT_OFFSETS, nextOffsets);
		}
		if (this.polledSinceOpen && this.consumerRecords != null && !this.consumerRecords.hasNext()) {
			this.kafkaConsumer.commitSync();
		}
		else if (!this.offsetsToCommit.isEmpty()) {
			this.kafkaConsumer.commitSync(this.offsetsToCommit);
		}
	}

	@Override
	public void close() {
		if (this.kafkaConsumer != null) {
			this.kafkaConsumer.close();
		}
	}

}
