package techvoyage.co.ke.Weather_Station_Simulator.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "weather_readings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "temperature_c", nullable = false)
    private Double temperatureC;

    @Column(name = "wind_speed_kmh", nullable = false)
    private Double windSpeedKmh;

    @Column(name = "pressure_hpa", nullable = false)
    private Double pressureHpa;

    @Column(name = "battery_level", nullable = false)
    private Double batteryLevel;

    @Column(name = "station_id", nullable = false)
    private String stationId;

    @Column(name = "gps_location", nullable = false)
    private String gpsLocation;

    @Column(name = "captured_at", nullable = false)
    private String capturedAt;           // ISO string: "2026-04-05T00:12:53"
}
