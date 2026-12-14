package achlaq.co.transactionreconengine.core.service;

import achlaq.co.transactionreconengine.core.model.OutboxEventEntity;
import achlaq.co.transactionreconengine.core.repository.OutboxEventRepository;
import achlaq.co.transactionreconengine.ledger.dto.LedgerEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxRelayService {

    private static final int BATCH_SIZE = 100;

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "1000")
    @Transactional
    public void relayEvents() {
        List<OutboxEventEntity> events = outboxEventRepository.findUnprocessedBatchForUpdate(BATCH_SIZE);

        for (OutboxEventEntity event : events) {
            try {
                LedgerEvent ledgerEvent = objectMapper.readValue(event.getPayload(), LedgerEvent.class);

                // Block briefly for broker ack so processed=true is only persisted when Kafka confirms receipt
                kafkaTemplate.send(event.getEventType(), event.getAggregateId(), ledgerEvent)
                        .get(5, TimeUnit.SECONDS);

                event.setProcessed(true);
                outboxEventRepository.save(event);
                log.info("Relayed outbox event ID {} to topic {}", event.getId(), event.getEventType());
            } catch (Exception e) {
                log.error("Failed to relay outbox event ID {}. Will retry on next poll.", event.getId(), e);
            }
        }
    }
}
