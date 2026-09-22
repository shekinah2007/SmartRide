package com.smartride.smartride.routing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SharedRouteService {

    private final RouteCalculator routeCalculator;
    private final DetourService detourService;

    public List<double[]> findBestSharedRoute(
            double[] driverLocation,
            double[] passenger1Pickup,
            double[] passenger1Dropoff,
            double[] passenger2Pickup,
            double[] passenger2Dropoff,
            List<double[]> originalRoute
    ) {

        List<List<double[]>> possibleRoutes =
                new ArrayList<>();

        // Passenger 1 pickup → Passenger 2 pickup
        possibleRoutes.add(List.of(
                driverLocation,
                passenger1Pickup,
                passenger2Pickup,
                passenger1Dropoff,
                passenger2Dropoff
        ));

        // Both pickups → Passenger 2 dropoff → Passenger 1 dropoff
        possibleRoutes.add(List.of(
                driverLocation,
                passenger1Pickup,
                passenger2Pickup,
                passenger2Dropoff,
                passenger1Dropoff
        ));

        // Passenger 1 completes before Passenger 2
        possibleRoutes.add(List.of(
                driverLocation,
                passenger1Pickup,
                passenger1Dropoff,
                passenger2Pickup,
                passenger2Dropoff
        ));

        // Passenger 2 pickup → Passenger 1 pickup
        possibleRoutes.add(List.of(
                driverLocation,
                passenger2Pickup,
                passenger1Pickup,
                passenger1Dropoff,
                passenger2Dropoff
        ));

        // Both pickups → Passenger 2 dropoff → Passenger 1 dropoff
        possibleRoutes.add(List.of(
                driverLocation,
                passenger2Pickup,
                passenger1Pickup,
                passenger2Dropoff,
                passenger1Dropoff
        ));

        // Passenger 2 completes before Passenger 1
        possibleRoutes.add(List.of(
                driverLocation,
                passenger2Pickup,
                passenger2Dropoff,
                passenger1Pickup,
                passenger1Dropoff
        ));

        double bestDistance = Double.MAX_VALUE;

        List<double[]> bestRoute = null;

        for (List<double[]> route : possibleRoutes) {

            double routeDistance =
                    routeCalculator.calculateTotalDistance(
                            route
                    );

            double detour =
                    detourService.calculateDetour(
                            originalRoute,
                            route
                    );

            if (detourService.isDetourAcceptable(detour)
                    && routeDistance < bestDistance) {

                bestDistance = routeDistance;
                bestRoute = route;
            }
        }

        return bestRoute;
    }
}