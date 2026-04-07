package techvoyage.co.ke.Weather_Station_Simulator.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import techvoyage.co.ke.Weather_Station_Simulator.dtos.WeatherReadingDTO;
import techvoyage.co.ke.Weather_Station_Simulator.enums.SyncStatus;
import techvoyage.co.ke.Weather_Station_Simulator.models.OutboxRecord;
import techvoyage.co.ke.Weather_Station_Simulator.repositories.OutboxRepository;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final KafkaForwardingService kafkaForwardingService;

    /**
     * Serialize the DTO, write to outbox as PENDING, then immediately try to forward.
     * If Kafka is down the record stays PENDING for the next flush cycle.
     */
    @Transactional
    public void writeAndForward(WeatherReadingDTO dto) {
        String payload = kafkaForwardingService.serialize(dto);
        if (payload == null) return;

        OutboxRecord record = OutboxRecord.builder()
                .stationId(dto.getStationId())
                .payload(payload)
                .syncStatus(SyncStatus.PENDING)
                .createdAt(LocalDateTime.now().toString())
                .build();

        outboxRepository.save(record);
        attemptForward(record);
    }

    /**
     * Retry all PENDING outbox records in chronological order.
     * Called by the scheduler on every flush cycle.
     */
    @Transactional
    public void flushPending() {
        if (!kafkaForwardingService.isBrokerReachable()) {
            log.debug("Broker unreachable — skipping outbox flush");
            return;
        }

        List<OutboxRecord> pending = outboxRepository
                .findBySyncStatusOrderByCreatedAtAsc(SyncStatus.PENDING);

        if (pending.isEmpty()) return;

        log.info("Flushing {} pending outbox record(s)...", pending.size());
        pending.forEach(this::attemptForward);
    }

    private void attemptForward(OutboxRecord record) {
        boolean success = kafkaForwardingService.forward(record.getStationId(), record.getPayload());

        if (success) {
            record.setSyncStatus(SyncStatus.SYNCED);
            record.setSyncedAt(LocalDateTime.now().toString());
        } else {
            record.setSyncStatus(SyncStatus.PENDING);
            record.setRetryCount(record.getRetryCount() + 1);
        }

        outboxRepository.save(record);
    }
}
