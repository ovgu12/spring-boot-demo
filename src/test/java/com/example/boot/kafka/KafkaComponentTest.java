package com.example.boot.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;

class KafkaComponentTest {

    @Test
    void producerSendsToConfiguredTopic() {
        var template = (KafkaTemplate<String, String>) mock(KafkaTemplate.class);
        var producer = new KafkaProducer(template);

        producer.sendMessage("payload");

        verify(template).send(KafkaConfig.TEST_TOPIC, "payload");
    }

    @Test
    void consumerAcceptsRecord() {
        var consumer = new KafkaConsumer();
        var record = new ConsumerRecord<>(KafkaConfig.TEST_TOPIC, 0, 0L, "key", "payload");

        consumer.receive(record);
    }
}

