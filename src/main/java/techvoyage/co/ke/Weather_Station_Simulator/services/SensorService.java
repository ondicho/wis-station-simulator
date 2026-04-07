package techvoyage.co.ke.Weather_Station_Simulator.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import techvoyage.co.ke.Weather_Station_Simulator.dtos.WeatherReadingDTO;
import techvoyage.co.ke.Weather_Station_Simulator.models.WeatherReading;
import techvoyage.co.ke.Weather_Station_Simulator.repositories.WeatherReadingRepository;
import techvoyage.co.ke.Weather_Station_Simulator.util.HibernationGuard;

import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorService {

    private final WeatherReadingRepository readingRepository;
    private final HibernationGuard hibernationGuard;

    @Value("${station.id}")
    private String stationId;

    @Value("${station.gps-location}")
    private String gpsLocation;

    private final Random random = new Random();

    // Battery drains slowly each cycle, recharges via solar simulation
    private double batteryLevel = 85.0;

    public WeatherReadingDTO generateAndPersist() {
        simulateBatteryDrain();
        hibernationGuard.updateBattery(batteryLevel);

        if (hibernationGuard.isHibernating()) {
            log.warn("[{}] Battery at {}% — station HIBERNATING. Skipping reading.",
                    stationId, String.format("%.1f", batteryLevel));
            return null;
        }

        WeatherReadingDTO dto = WeatherReadingDTO.builder()
                .stationId(stationId)
                .gpsLocation(gpsLocation)
                .temperatureC(randomBetween(-5.0, 45.0))
                .windSpeedKmh(randomBetween(0.0, 120.0))
                .pressureHpa(randomBetween(980.0, 1040.0))
                .batteryLevel(batteryLevel)
                .capturedAt(LocalDateTime.now())
                .build();

        // Persist locally first — always
        WeatherReading entity = WeatherReading.builder()
                .stationId(dto.getStationId())
                .gpsLocation(dto.getGpsLocation())
                .temperatureC(dto.getTemperatureC())
                .windSpeedKmh(dto.getWindSpeedKmh())
                .pressureHpa(dto.getPressureHpa())
                .batteryLevel(dto.getBatteryLevel())
                .capturedAt(dto.getCapturedAt().toString())
                .build();

        readingRepository.save(entity);
        log.info("[{}] Reading captured — Temp: {}°C, Wind: {} km/h, Pressure: {} hPa, Battery: {}%",
                stationId,
                String.format("%.1f", dto.getTemperatureC()),
                String.format("%.1f", dto.getWindSpeedKmh()),
                String.format("%.1f", dto.getPressureHpa()),
                String.format("%.1f", batteryLevel));

        return dto;
    }

    private void simulateBatteryDrain() {
        // Drain ~0.5% per cycle, recover slightly if "sunny" (random)
        double drain = 0.5;
        double solarRecharge = random.nextBoolean() ? randomBetween(0.1, 0.4) : 0.0;
        batteryLevel = Math.max(0.0, Math.min(100.0, batteryLevel - drain + solarRecharge));
    }

    private double randomBetween(double min, double max) {
        return Math.round((min + (max - min) * random.nextDouble()) * 10.0) / 10.0;
    }
}
