package com.smartride.smartride.ride.service;

import com.smartride.smartride.config.RideSharingConfig;
import com.smartride.smartride.ride.dto.RideRequestDTO;
import com.smartride.smartride.ride.entity.Ride;
import com.smartride.smartride.ride.enums.RideStatus;
import com.smartride.smartride.ride.repository.RideRepository;
import com.smartride.smartride.routing.service.DetourService;
import com.smartride.smartride.routing.service.RouteService;
import com.smartride.smartride.routing.service.SharedRouteService;
import com.smartride.smartride.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RideSharingService {

    private final SharedRouteService sharedRouteService;
    private final DetourService detourService;
    private final RideRepository rideRepository;
    private final RouteService routeService;
    private final RideSharingConfig rideSharingConfig;

    public Ride findShareableRide(
            RideRequestDTO newRequest
    ) {

        List<Ride> activeRides =
                rideRepository.findByStatusIn(
                        List.of(
                                RideStatus.MATCHED,
                                RideStatus.IN_PROGRESS
                        )
                );

        for (Ride existingRide : activeRides) {

            if (existingRide.getDriver() == null) {
                continue;
            }

            User driver = existingRide.getDriver();

            if (driver.getCurrentLatitude() == null ||
                    driver.getCurrentLongitude() == null) {
                continue;
            }

            if (canShareRide(
                    existingRide,
                    newRequest,
                    driver.getCurrentLatitude(),
                    driver.getCurrentLongitude()
            )) {
                return existingRide;
            }
        }

        return null;
    }

    public boolean canShareRide(
            Ride existingRide,
            RideRequestDTO newRequest,
            double driverLatitude,
            double driverLongitude
    ) {

        List<double[]> originalRoute = new ArrayList<>();

        originalRoute.add(new double[]{
                driverLatitude,
                driverLongitude
        });

        originalRoute.add(new double[]{
                existingRide.getPickupLatitude(),
                existingRide.getPickupLongitude()
        });

        originalRoute.add(new double[]{
                existingRide.getDropoffLatitude(),
                existingRide.getDropoffLongitude()
        });

        List<double[]> bestSharedRoute =
                sharedRouteService.findBestSharedRoute(

                        new double[]{
                                driverLatitude,
                                driverLongitude
                        },

                        new double[]{
                                existingRide.getPickupLatitude(),
                                existingRide.getPickupLongitude()
                        },

                        new double[]{
                                existingRide.getDropoffLatitude(),
                                existingRide.getDropoffLongitude()
                        },

                        new double[]{
                                newRequest.getPickupLatitude(),
                                newRequest.getPickupLongitude()
                        },

                        new double[]{
                                newRequest.getDropoffLatitude(),
                                newRequest.getDropoffLongitude()
                        },

                        originalRoute
                );

        if (bestSharedRoute == null) {
            return false;
        }

        double detour =
                detourService.calculateDetour(
                        originalRoute,
                        bestSharedRoute
                );

        return detourService.isDetourAcceptable(detour);
    }

    private boolean isPickupWithinTolerance(
            double driverLatitude,
            double driverLongitude,
            double pickupLatitude,
            double pickupLongitude
    ) {

        double distance = routeService.calculateDistance(
                driverLatitude,
                driverLongitude,
                pickupLatitude,
                pickupLongitude
        );

        return distance <=rideSharingConfig.getMaxPickupToleranceKm();
    }
}