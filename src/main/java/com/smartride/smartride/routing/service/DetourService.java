package com.smartride.smartride.routing.service;

import com.smartride.smartride.config.RideSharingConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DetourService {

    private final RouteCalculator routeCalculator;
    private final RideSharingConfig rideSharingConfig;

    public double calculateDetour(
            List<double[]> originalRoute,
            List<double[]> sharedRoute
    ) {

        double originalDistance =
                routeCalculator.calculateTotalDistance(
                        originalRoute
                );

        double sharedDistance =
                routeCalculator.calculateTotalDistance(
                        sharedRoute
                );

        return sharedDistance - originalDistance;
    }

    public boolean isDetourAcceptable(
            double detourKm
    ) {

        return detourKm <=
                rideSharingConfig.getMaxDetourKm();
    }
}