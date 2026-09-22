package com.smartride.smartride.ride.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DriverLocationDTO {
    @NotNull
    @DecimalMax("90.0")
    @DecimalMin("-90.0")
    private Double latitude;

    @NotNull
    @DecimalMax("180.0")
    @DecimalMin("-180.0")
    private Double longitude;

    @NotNull
    private Boolean available;
}