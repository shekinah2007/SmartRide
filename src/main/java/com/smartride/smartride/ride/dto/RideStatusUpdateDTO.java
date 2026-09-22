package com.smartride.smartride.ride.dto;

import com.smartride.smartride.ride.enums.RideStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RideStatusUpdateDTO {
    @NotNull
    private RideStatus status;
}
