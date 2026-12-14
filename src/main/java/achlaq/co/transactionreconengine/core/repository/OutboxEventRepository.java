package achlaq.co.transactionreconengine.core.repository;

import achlaq.co.transactionreconengine.core.model.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, Long> {

    List<OutboxEventEntity> findByProcessedFalse();

    /**
     * Multi-instance safe batch polling using PostgreSQL row-level locking
     * (FOR UPDATE SKIP LOCKED) backed by partial index idx_outbox_unprocessed.
     */
    @Query(value = """
            SELECT * FROM outbox_events
            WHERE processed = false
            ORDER BY created_at ASC
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEventEntity> findUnprocessedBatchForUpdate(@Param("batchSize") int batchSize);
}
