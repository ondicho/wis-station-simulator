package techvoyage.co.ke.Weather_Station_Simulator.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import techvoyage.co.ke.Weather_Station_Simulator.dtos.WeatherReadingDTO;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaForwardingService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topic.weather-data:weather-data}")
    private String topic;

    @Value("${kafka.forward.timeout-seconds:5}")
    private int timeoutSeconds;

    // Circuit-breaker state
    private final AtomicBoolean brokerReachable = new AtomicBoolean(true);
    private final AtomicLong nextRetryAt = new AtomicLong(0);
    private final AtomicLong backoffMs = new AtomicLong(5_000);

    private static final long MIN_BACKOFF_MS = 5_000;
    private static final long MAX_BACKOFF_MS = 5 * 60 * 1_000L; // 5 minutes

    /**
     * Attempts to publish to Kafka with exponential backoff circuit-breaker.
     * If broker was recently unreachable, skips the attempt entirely
     * until the backoff window expires — no spam, no blocking threads.
     */
    public boolean forward(String stationId, String payload) {
        if (!canAttempt()) {
            log.debug("[{}] Broker in backoff — skipping, next retry in {}s",
                    stationId, (nextRetryAt.get() - System.currentTimeMillis()) / 1000);
            return false;
        }

        try {
            kafkaTemplate.send(topic, stationId, payload)
                    .get(timeoutSeconds, TimeUnit.SECONDS);
            onSuccess(stationId);
            return true;

        } catch (TimeoutException e) {
            onFailure(stationId, "Send timed out after " + timeoutSeconds + "s");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[{}] Kafka forward interrupted", stationId);
        } catch (Exception e) {
            String reason = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            onFailure(stationId, reason);
        }
        return false;
    }

    public String serialize(WeatherReadingDTO dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize WeatherReadingDTO", e);
            return null;
        }
    }

    public boolean isBrokerReachable() {
        return brokerReachable.get();
    }

    private boolean canAttempt() {
        if (brokerReachable.get()) return true;
        return System.currentTimeMillis() >= nextRetryAt.get();
    }

    private void onSuccess(String stationId) {
        if (!brokerReachable.get()) {
            log.info("[{}] Kafka broker reconnected — resuming live forwarding", stationId);
        }
        brokerReachable.set(true);
        backoffMs.set(MIN_BACKOFF_MS);
        nextRetryAt.set(0);
    }

    private void onFailure(String stationId, String reason) {
        long nextBackoff = Math.min(backoffMs.get() * 2, MAX_BACKOFF_MS);
        backoffMs.set(nextBackoff);
        nextRetryAt.set(System.currentTimeMillis() + nextBackoff);
        brokerReachable.set(false);
        log.warn("[{}] Kafka unavailable — buffered in outbox. Reason: {}. Next retry in {}s",
                stationId, reason, nextBackoff / 1000);
    }
}
