package achlaq.co.transactionreconengine.ledger.event;

import achlaq.co.transactionreconengine.ledger.dto.LedgerEvent;
import achlaq.co.transactionreconengine.ledger.service.LedgerService;
import achlaq.co.transactionreconengine.recon.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LedgerEventListener {

    private static final String DEFAULT_SOURCE_SYSTEM = "INTERNAL_SWITCH";

    private final LedgerService ledgerService;
    private final ReconciliationService reconciliationService;

    @KafkaListener(
            topics = "${app.kafka.topics.ledger}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onLedgerEvent(LedgerEvent event) {
        log.info("Received ledger event: {}", event.getJournalId());
        ledgerService.postJournalFromEvent(event);
        // Resolve eventual consistency: re-run reconciliation once the ledger journal is committed
        reconciliationService.reconcileIfSnapshotExists(DEFAULT_SOURCE_SYSTEM, event.getReferenceId());
    }
}
