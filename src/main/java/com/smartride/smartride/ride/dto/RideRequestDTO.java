package com.smartride.smartride.ride.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RideRequestDTO {

    @NotNull
    @DecimalMax("90.0")
    @DecimalMin("-90.0")
    private Double pickupLatitude;

    @NotNull
    @DecimalMax("180.0")
    @DecimalMin("-180.0")
    private double pickupLongitude;

    @NotNull
    @DecimalMax("90.0")
    @DecimalMin("-90.0")
    private double dropoffLatitude;

    @NotNull
    @DecimalMax("180.0")
    @DecimalMin("-180.0")
    private double dropoffLongitude;

}
