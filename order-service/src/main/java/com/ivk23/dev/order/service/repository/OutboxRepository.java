package com.ivk23.dev.order.service.repository;

import com.ivk23.dev.order.service.entity.Outbox;
import org.springframework.data.repository.CrudRepository;

public interface OutboxRepository extends CrudRepository<Outbox, Long> {
}
