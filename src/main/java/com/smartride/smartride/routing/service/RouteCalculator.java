package com.smartride.smartride.routing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteCalculator {

    private final RouteService routeService;

    public double calculateTotalDistance(
            List<double[]> locations
    ) {

        double totalDistance = 0.0;

        for (int i = 0; i < locations.size() - 1; i++) {

            double[] current = locations.get(i);
            double[] next = locations.get(i + 1);

            totalDistance +=
                    routeService.calculateDistance(
                            current[0],
                            current[1],
                            next[0],
                            next[1]
                    );
        }

        return totalDistance;
    }
}
