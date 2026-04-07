package techvoyage.co.ke.Weather_Station_Simulator.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import techvoyage.co.ke.Weather_Station_Simulator.enums.StationStatus;

@Component
public class HibernationGuard {

    @Value("${station.hibernation-threshold:15.0}")
    private double hibernationThreshold;

    private volatile double currentBatteryLevel = 100.0;
    private volatile StationStatus status = StationStatus.ONLINE;

    public void updateBattery(double batteryLevel) {
        this.currentBatteryLevel = batteryLevel;
        this.status = batteryLevel < hibernationThreshold
                ? StationStatus.HIBERNATING
                : StationStatus.ONLINE;
    }

    public boolean isHibernating() {
        return status == StationStatus.HIBERNATING;
    }

    public StationStatus getStatus() {
        return status;
    }

    public double getCurrentBatteryLevel() {
        return currentBatteryLevel;
    }
}
