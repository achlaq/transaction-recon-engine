package achlaq.co.transactionreconengine.recon.repository;

import achlaq.co.transactionreconengine.recon.model.ReconResult;
import achlaq.co.transactionreconengine.recon.model.ReconStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReconResultRepository extends JpaRepository<ReconResult, Long> {
    Optional<ReconResult> findBySourceSystemAndReferenceId(String sourceSystem, String referenceId);

    List<ReconResult> findByStatus(ReconStatus status);

    @Query("SELECT r FROM ReconResult r WHERE r.matchedAt >= :startOfDay AND r.matchedAt < :endOfDay AND r.status = :status")
    List<ReconResult> findByMatchedAtBetweenAndStatus(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("status") ReconStatus status
    );
}