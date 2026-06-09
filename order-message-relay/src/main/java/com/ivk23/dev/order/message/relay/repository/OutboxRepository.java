package com.ivk23.dev.order.message.relay.repository;

import com.ivk23.dev.order.message.relay.entity.Outbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, Long> {

    /**
     * <p>
     * This method must be called within a @Transactional context for "FOR UPDATE" to work correctly!
     * It is Postgres specific!
     * </p>
     * <pre>
     *     Postgres does the following, row by row:
     *     - Finds a candidate row.
     *     - Tries to acquire a row-level write lock on it.
     *     - If the lock is free - takes it, returns the row.
     *     - If the lock is already held by another transaction - silently skips it and moves to the next candidate.
     * </pre>
     */
    @Query(value = """
            SELECT * FROM outbox
            WHERE processed_at IS NULL
            ORDER BY id
            LIMIT 100
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Outbox> findAndLockUnprocessedEvents();

    @Modifying
    @Query(value = """
            UPDATE outbox SET processed_at = NOW()
            WHERE id IN (:ids)
            """, nativeQuery = true)
    int markAsProcessed(List<Long> ids);

}
