package com.kafkapublisher.service;

import com.kafkapublisher.model.KafkaEnvironment;
import com.kafkapublisher.model.KafkaMessage;
import com.kafkapublisher.model.PublishResult;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Service responsible for publishing messages to Kafka.
 * Manages connections to different Kafka environments.
 */
@Service
public class KafkaPublisherService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPublisherService.class);

    // Cache producers per environment to avoid recreating them
    private final Map<String, KafkaProducer<String, String>> producerCache = new ConcurrentHashMap<>();

    /**
     * Publish a message to Kafka.
     *
     * @param message     The message to publish
     * @param environment The target environment
     * @return PublishResult indicating success or failure
     */
    public PublishResult publish(KafkaMessage message, KafkaEnvironment environment) {
        long startTime = System.currentTimeMillis();

        try {
            KafkaProducer<String, String> producer = getOrCreateProducer(environment);

            ProducerRecord<String, String> record = createRecord(message);

            Future<RecordMetadata> future = producer.send(record);

            // Wait for acknowledgment (with timeout)
            RecordMetadata metadata = future.get(30, TimeUnit.SECONDS);

            long latency = System.currentTimeMillis() - startTime;

            logger.info("Message published successfully to topic '{}', partition {}, offset {}",
                metadata.topic(), metadata.partition(), metadata.offset());

            message.setStatus(KafkaMessage.MessageStatus.SENT);

            return PublishResult.success(
                metadata.topic(),
                metadata.partition(),
                metadata.offset(),
                latency
            );

        } catch (Exception e) {
            logger.error("Failed to publish message to topic '{}': {}", message.getTopic(), e.getMessage(), e);

            message.setStatus(KafkaMessage.MessageStatus.FAILED);
            message.setErrorMessage(e.getMessage());

            return PublishResult.failure(message.getTopic(), e.getMessage());
        }
    }

    /**
     * Test connection to a Kafka environment.
     *
     * @param environment The environment to test
     * @return true if connection is successful
     */
    public boolean testConnection(KafkaEnvironment environment) {
        try {
            KafkaProducer<String, String> producer = getOrCreateProducer(environment);
            // Try to get metadata to verify connection
            producer.partitionsFor("__consumer_offsets");
            logger.info("Connection test successful for environment: {}", environment.getName());
            return true;
        } catch (Exception e) {
            logger.error("Connection test failed for environment '{}': {}",
                environment.getName(), e.getMessage());
            return false;
        }
    }

    /**
     * Close producer for a specific environment (useful when config changes).
     */
    public void closeProducer(String environmentName) {
        KafkaProducer<String, String> producer = producerCache.remove(environmentName);
        if (producer != null) {
            try {
                producer.close();
                logger.info("Closed producer for environment: {}", environmentName);
            } catch (Exception e) {
                logger.warn("Error closing producer for environment '{}': {}",
                    environmentName, e.getMessage());
            }
        }
    }

    /**
     * Close all producers (called on application shutdown).
     */
    public void closeAll() {
        producerCache.forEach((name, producer) -> {
            try {
                producer.close();
            } catch (Exception e) {
                logger.warn("Error closing producer: {}", e.getMessage());
            }
        });
        producerCache.clear();
    }

    private KafkaProducer<String, String> getOrCreateProducer(KafkaEnvironment environment) {
        return producerCache.computeIfAbsent(environment.getName(), name -> {
            logger.info("Creating new Kafka producer for environment: {}", name);
            Properties props = buildProducerProperties(environment);
            return new KafkaProducer<>(props);
        });
    }

    private Properties buildProducerProperties(KafkaEnvironment environment) {
        Properties props = new Properties();

        // Basic configuration
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, environment.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        // Reliability settings
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, 1000);

        // Performance settings
        props.put(ProducerConfig.LINGER_MS_CONFIG, 1);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);

        // Timeout settings
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 60000);

        // Security configuration
        if (environment.isSslEnabled()) {
            configureSsl(props, environment);
        }

        // SASL configuration (if needed)
        if (environment.getSaslMechanism() != null && !environment.getSaslMechanism().isEmpty()) {
            configureSasl(props, environment);
        }

        return props;
    }

    private void configureSsl(Properties props, KafkaEnvironment environment) {
        props.put("security.protocol", environment.getSecurityProtocol());

        if (environment.getTruststorePath() != null && !environment.getTruststorePath().isEmpty()) {
            props.put("ssl.truststore.location", environment.getTruststorePath());
            props.put("ssl.truststore.password", environment.getTruststorePassword());
        }

        if (environment.getKeystorePath() != null && !environment.getKeystorePath().isEmpty()) {
            props.put("ssl.keystore.location", environment.getKeystorePath());
            props.put("ssl.keystore.password", environment.getKeystorePassword());
        }
    }

    private void configureSasl(Properties props, KafkaEnvironment environment) {
        props.put("sasl.mechanism", environment.getSaslMechanism());

        if ("PLAIN".equals(environment.getSaslMechanism())) {
            String jaasConfig = String.format(
                "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
                environment.getSaslUsername(),
                environment.getSaslPassword()
            );
            props.put("sasl.jaas.config", jaasConfig);
        }
    }

    private ProducerRecord<String, String> createRecord(KafkaMessage message) {
        List<Header> headers = new ArrayList<>();

        // Convert message headers to Kafka headers
        if (message.getHeaders() != null) {
            message.getHeaders().forEach((key, value) -> {
                headers.add(new RecordHeader(key, value.getBytes(StandardCharsets.UTF_8)));
            });
        }

        // Create record with or without partition
        if (message.getPartition() != null) {
            return new ProducerRecord<>(
                message.getTopic(),
                message.getPartition(),
                message.getKey(),
                message.getPayload(),
                headers
            );
        } else {
            return new ProducerRecord<>(
                message.getTopic(),
                null,
                message.getKey(),
                message.getPayload(),
                headers
            );
        }
    }
}
