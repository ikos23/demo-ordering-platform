package com.ivk23.dev.order.message.relay.service;

import com.ivk23.dev.order.message.relay.entity.Outbox;
import com.ivk23.dev.order.message.relay.repository.OutboxRepository;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class MessageRelayService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageRelayService.class);

    @Value("${spring.kafka.topic.name}")
    private String topic;

    private final OutboxRepository outboxRepository;
    private final TransactionTemplate transactionTemplate;
    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    public MessageRelayService(OutboxRepository outboxRepository,
                               TransactionTemplate transactionTemplate,
                               KafkaTemplate<String, byte[]> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.transactionTemplate = transactionTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 15000)
    public void sendOrderEvents() {
        transactionTemplate.executeWithoutResult((status) -> {
            final var events = outboxRepository.findAndLockUnprocessedEvents();
            if (events.isEmpty()) {
                LOGGER.info("😬No unprocessed events found. Doing nothing.");
                return;
            }

            LOGGER.info("📝Received {} unprocessed events.", events.size());

            final var acks = new ArrayList<CompletableFuture<SendResult<String, byte[]>>>(events.size());

            for (final var event : events) {
                final var rec = new ProducerRecord<String, byte[]>(
                        topicFor(event.getAggregateType()),
                        null, // partition: let Kafka decide from key
                        event.getAggregateId(), // key => ordering per aggregate
                        new ObjectMapper().writeValueAsBytes(event.getPayload()),
                        toKafkaHeaders(event.getEventId(), event.getEventType())
                );

                acks.add(kafkaTemplate.send(rec));             // async
            }

            // Wait for ALL broker acks before marking processed.
            // If any throw, the whole tx rolls back and those rows stay unprocessed.
            for (var ack : acks) {
                try {
                    ack.get(30, TimeUnit.SECONDS);
                } catch (InterruptedException | ExecutionException | TimeoutException e) {
                    LOGGER.error("🚨Error occurred while getting Kafka acknowledgements.", e);
                    throw new RuntimeException(e);
                }
            }

            final var processedIds = events.stream().map(Outbox::getId).toList();
            outboxRepository.markAsProcessed(processedIds);

            LOGGER.info("✅Marked {} events as processed.", processedIds.size());
        });
    }

    private String topicFor(String eventType) {
        // since this is a demo project
        return topic;
    }

    private List<Header> toKafkaHeaders(UUID eventId, String eventType) {
        final List<Header> headers = new ArrayList<>();
        headers.add(new RecordHeader("eventId", eventId.toString().getBytes()));
        headers.add(new RecordHeader("eventType", eventType.getBytes()));
        return headers;
    }

}
