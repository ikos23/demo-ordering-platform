package com.ivk23.dev.order.message.consumer.service;

import com.ivk23.dev.order.message.consumer.model.EventType;
import com.ivk23.dev.order.message.consumer.repository.ProcessedEventRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;

@Service
public class OrderPlacedHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderPlacedHandler.class);

    private static final String CONSUMER_NAME = "order-placed-message-consumer";
    private static final String EVENT_ID = "eventId";
    private static final String EVENT_TYPE = "eventType";

    private final ProcessedEventRepository processedEvents;
    private final TransactionTemplate transactionTemplate;

    public OrderPlacedHandler(ProcessedEventRepository processedEvents, TransactionTemplate transactionTemplate) {
        this.processedEvents = processedEvents;
        this.transactionTemplate = transactionTemplate;
    }

    @KafkaListener(topics = "${spring.kafka.topic.name}")
    public void handle(ConsumerRecord<String, byte[]> record, Acknowledgment ack) {
        final var eventId = extractEventId(record);
        final var eventType = extractEventType(record);

        transactionTemplate.executeWithoutResult((status) -> {
            // 1. We try to claim this event. If duplicate, INSERT throws unique violation.
            try {
                processedEvents.insert(eventId, CONSUMER_NAME, OffsetDateTime.now());

                // 2. Do the business work.
                if (Objects.requireNonNull(eventType) == EventType.ORDER_CREATED) {
                    final var event = new String(record.value(), UTF_8);
                    LOGGER.info("Processed event: \n\n{}\n", event); // here we can do some real stuff
                }

                // 3. Transaction commits -> processed_events row + business logic durable together.
                ack.acknowledge();
            } catch (DataIntegrityViolationException ex) {
                LOGGER.info("Duplicate event {}, skipping.", eventId);
                ack.acknowledge();
                status.setRollbackOnly();
            } catch (Exception ex) {
                LOGGER.error("Error processing event {}, rolling back. Error: {}", eventId, ex.getMessage(), ex);
                throw ex;
            }
        });

    }

    private UUID extractEventId(ConsumerRecord<?, ?> record) {
        final Header eventIdHeader = record.headers().lastHeader(EVENT_ID);

        if (eventIdHeader == null) {
            throw new IllegalStateException("Missing %s header.".formatted(EVENT_ID));
        }

        return UUID.fromString(new String(eventIdHeader.value(), UTF_8));
    }

    private EventType extractEventType(ConsumerRecord<?, ?> record) {
        final Header eventTypeHeader = record.headers().lastHeader(EVENT_TYPE);

        if (eventTypeHeader == null) {
            throw new IllegalStateException("Missing %s header.".formatted(EVENT_TYPE));
        }

        return EventType.valueOf(new String(eventTypeHeader.value(), UTF_8));
    }
}
