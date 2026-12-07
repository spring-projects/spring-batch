/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.batch.infrastructure.item.kafka;

import java.time.Duration;
import java.util.Properties;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;

import org.springframework.batch.infrastructure.item.kafka.KafkaItemReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Mathieu Ouellet
 * @author Mahmoud Ben Hassine
 */
class KafkaItemReaderTests {

	@Test
	void testValidation() {
		Exception exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(null, "topic", 0));
		assertEquals("Consumer properties must not be null", exception.getMessage());

		exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(new Properties(), "topic", 0));
		assertEquals("bootstrap.servers property must be provided", exception.getMessage());

		Properties consumerProperties = new Properties();
		consumerProperties.put("bootstrap.servers", "mockServer");
		exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(consumerProperties, "topic", 0));
		assertEquals("group.id property must be provided", exception.getMessage());

		consumerProperties.put("group.id", "1");
		exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(consumerProperties, "topic", 0));
		assertEquals("key.deserializer property must be provided", exception.getMessage());

		consumerProperties.put("key.deserializer", StringDeserializer.class.getName());
		exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(consumerProperties, "topic", 0));
		assertEquals("value.deserializer property must be provided", exception.getMessage());

		consumerProperties.put("value.deserializer", StringDeserializer.class.getName());
		exception = assertThrows(IllegalArgumentException.class,
				() -> new KafkaItemReader<>(consumerProperties, "", 0));
		assertEquals("Topic name must not be null or empty", exception.getMessage());

		exception = assertThrows(Exception.class, () -> new KafkaItemReader<>(consumerProperties, "topic"));
		assertEquals("At least one partition must be provided", exception.getMessage());

		KafkaItemReader<String, String> reader = new KafkaItemReader<>(consumerProperties, "topic", 0);

		exception = assertThrows(IllegalArgumentException.class, () -> reader.setPollTimeout(null));
		assertEquals("pollTimeout must not be null", exception.getMessage());

		exception = assertThrows(IllegalArgumentException.class, () -> reader.setPollTimeout(Duration.ZERO));
		assertEquals("pollTimeout must not be zero", exception.getMessage());

		exception = assertThrows(IllegalArgumentException.class, () -> reader.setPollTimeout(Duration.ofSeconds(-1)));
		assertEquals("pollTimeout must not be negative", exception.getMessage());
	}

}
