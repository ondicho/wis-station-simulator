package techvoyage.co.ke.Weather_Station_Simulator.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import techvoyage.co.ke.Weather_Station_Simulator.models.WeatherReading;

@Repository
public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {
}

