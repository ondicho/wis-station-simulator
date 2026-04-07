package techvoyage.co.ke.Weather_Station_Simulator.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import techvoyage.co.ke.Weather_Station_Simulator.dtos.WeatherReadingDTO;
import techvoyage.co.ke.Weather_Station_Simulator.services.OutboxService;
import techvoyage.co.ke.Weather_Station_Simulator.services.SensorService;

@Slf4j
@Component
@RequiredArgsConstructor
public class StationScheduler {

    private final SensorService sensorService;
    private final OutboxService outboxService;

    /**
     * Every 30s — generate a reading and attempt to forward it.
     * If the station is hibernating, SensorService returns null and we skip.
     */
    @Scheduled(fixedRateString = "${scheduler.reading-interval:30000}")
    public void captureAndForward() {
        WeatherReadingDTO dto = sensorService.generateAndPersist();
        if (dto != null) {
            outboxService.writeAndForward(dto);
        }
    }

    /**
     * Every 60s — flush any PENDING outbox records (store-and-forward retry).
     * Runs independently of the reading cycle so reconnects are caught quickly.
     */
    @Scheduled(fixedRateString = "${scheduler.flush-interval:60000}")
    public void flushOutbox() {
        outboxService.flushPending();
    }
}
