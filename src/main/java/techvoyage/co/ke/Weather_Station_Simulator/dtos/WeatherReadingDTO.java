package techvoyage.co.ke.Weather_Station_Simulator.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherReadingDTO {

    private String stationId;
    private String gpsLocation;
    private Double temperatureC;
    private Double windSpeedKmh;
    private Double pressureHpa;
    private Double batteryLevel;
    private LocalDateTime capturedAt;
}
