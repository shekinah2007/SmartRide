package com.smartride.smartride.config;

import lombok.Getter;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class RideSharingConfig {

    private final double maxDetourKm=5.0;

    private final double maxPickupToleranceKm = 2.0;

    private final double maxDropoffToleranceKm = 2.0;

    private final double averageSpeedKmh = 30.0;

    public double getMaxDetourKm() {
        return maxDetourKm;
    }

    public double getMaxPickupToleranceKm() {
        return maxPickupToleranceKm;
    }

    public double getMaxDropoffToleranceKm() {
        return maxDropoffToleranceKm;
    }

    public double getAverageSpeedKmh() {
        return averageSpeedKmh;
    }
}
