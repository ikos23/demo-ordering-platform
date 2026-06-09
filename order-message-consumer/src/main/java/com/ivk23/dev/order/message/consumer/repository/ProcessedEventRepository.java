package com.ivk23.dev.order.message.consumer.repository;

import com.ivk23.dev.order.message.consumer.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ProcessedEventRepository extends CrudRepository<ProcessedEvent, UUID> {

    @Modifying
    @NativeQuery(value = "INSERT INTO processed_events (event_id, consumer_name, processed_at) VALUES (:eventId, :consumerName, :processedAt)")
    void insert(@Param("eventId") UUID eventId, @Param("consumerName") String consumerName, @Param("processedAt") OffsetDateTime processedAt);

}
