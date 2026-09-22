package com.smartride.smartride.ride.dto;

import com.smartride.smartride.ride.enums.RideStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class RideResponseDTO {

    private Long id;
    private Long riderId;
    private Long driverId;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    private RideStatus status;
    private LocalDateTime requestedAt;
    private Double estimatedDistanceKm;
    private Double estimatedTravelTimeMinutes;

}
