package com.smartride.smartride.ride.service;

import com.smartride.smartride.driver.service.DriverService;
import com.smartride.smartride.exceptions.ResourceNotFoundException;
import com.smartride.smartride.ride.dto.RideRequestDTO;
import com.smartride.smartride.ride.dto.RideResponseDTO;
import com.smartride.smartride.ride.entity.Ride;
import com.smartride.smartride.ride.enums.RideStatus;
import com.smartride.smartride.ride.repository.RideRepository;
import com.smartride.smartride.routing.service.RouteService;
import com.smartride.smartride.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RideService {

    private final RideRepository rideRepository;
    private final DriverService driverService;
    private final RideSharingService rideSharingService;
    private final RouteService routeService;


        public RideResponseDTO requestRide(
                RideRequestDTO request,
                User rider
        ) {

            Ride ride = new Ride();

            ride.setRider(rider);

            ride.setPickupLatitude(
                    request.getPickupLatitude()
            );

            ride.setPickupLongitude(
                    request.getPickupLongitude()
            );

            ride.setDropoffLatitude(
                    request.getDropoffLatitude()
            );

            ride.setDropoffLongitude(
                    request.getDropoffLongitude()
            );

            ride.setRequestedAt(
                    LocalDateTime.now()
            );

            /*
             * First try to share the ride
             * with an existing active ride.
             */
            Ride existingRide =
                    rideSharingService.findShareableRide(request);

            if (existingRide != null) {

                ride.setDriver(
                        existingRide.getDriver()
                );

                ride.setStatus(
                        RideStatus.MATCHED
                );

            } else {

                /*
                 * No shareable ride found.
                 * Find a new nearest driver.
                 */
                User driver =
                        driverService.findNearestDriver(
                                request.getPickupLatitude(),
                                request.getPickupLongitude()
                        );

                if (driver != null) {

                    ride.setDriver(driver);

                    ride.setStatus(
                            RideStatus.MATCHED
                    );

                    driver.setAvailable(false);

                } else {

                    ride.setStatus(
                            RideStatus.REQUESTED
                    );
                }
            }

            Ride savedRide =
                    rideRepository.save(ride);

            /*
             * Calculate direct route distance.
             */
            double distance =
                    routeService.calculateDistance(
                            savedRide.getPickupLatitude(),
                            savedRide.getPickupLongitude(),
                            savedRide.getDropoffLatitude(),
                            savedRide.getDropoffLongitude()
                    );

            /*
             * Calculate estimated travel time.
             */
            double travelTime =
                    routeService.calculateTravelTimeMinutes(
                            distance
                    );

            return new RideResponseDTO(
                    savedRide.getId(),
                    savedRide.getRider().getId(),
                    savedRide.getDriver() != null
                            ? savedRide.getDriver().getId()
                            : null,
                    savedRide.getPickupLatitude(),
                    savedRide.getPickupLongitude(),
                    savedRide.getDropoffLatitude(),
                    savedRide.getDropoffLongitude(),
                    savedRide.getStatus(),
                    savedRide.getRequestedAt(),
                    distance,
                    travelTime
            );
    }
    public RideResponseDTO updateRideStatus(
            Long rideId,
            RideStatus newStatus,
            User user
    ) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ride not found")
                );

        /*
         * Only the rider or assigned driver
         * can update the ride.
         */
        boolean isRider =
                ride.getRider().getId().equals(user.getId());

        boolean isDriver =
                ride.getDriver() != null
                        && ride.getDriver().getId().equals(user.getId());

        if (!isRider && !isDriver) {
            throw new RuntimeException(
                    "You are not authorized to update this ride"
            );
        }

        /*
         * Validate the status transition.
         */
        RideStatus currentStatus = ride.getStatus();

        if (!isValidStatusTransition(
                currentStatus,
                newStatus
        )) {
            throw new RuntimeException(
                    "Invalid ride status transition"
            );
        }

        ride.setStatus(newStatus);

        /*
         * When a ride is completed or cancelled,
         * the driver becomes available again.
         */
        if (newStatus == RideStatus.COMPLETED ||
                newStatus == RideStatus.CANCELLED) {

            if (ride.getDriver() != null) {
                ride.getDriver().setAvailable(true);
            }
        }

        Ride savedRide =
                rideRepository.save(ride);

        double distance =
                routeService.calculateDistance(
                        savedRide.getPickupLatitude(),
                        savedRide.getPickupLongitude(),
                        savedRide.getDropoffLatitude(),
                        savedRide.getDropoffLongitude()
                );

        double travelTime =
                routeService.calculateTravelTimeMinutes(
                        distance
                );

        return new RideResponseDTO(
                savedRide.getId(),
                savedRide.getRider().getId(),
                savedRide.getDriver() != null
                        ? savedRide.getDriver().getId()
                        : null,
                savedRide.getPickupLatitude(),
                savedRide.getPickupLongitude(),
                savedRide.getDropoffLatitude(),
                savedRide.getDropoffLongitude(),
                savedRide.getStatus(),
                savedRide.getRequestedAt(),
                distance,
                travelTime
        );
    }
    private boolean isValidStatusTransition(
            RideStatus currentStatus,
            RideStatus newStatus
    ) {

        if (currentStatus == newStatus) {
            return false;
        }

        return switch (currentStatus) {

            case REQUESTED ->
                    newStatus == RideStatus.MATCHED ||
                            newStatus == RideStatus.CANCELLED;

            case MATCHED ->
                    newStatus == RideStatus.IN_PROGRESS ||
                            newStatus == RideStatus.CANCELLED;

            case IN_PROGRESS ->
                    newStatus == RideStatus.COMPLETED;

            case COMPLETED, CANCELLED ->
                    false;
        };
    }
}