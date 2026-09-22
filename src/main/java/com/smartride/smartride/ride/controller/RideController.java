package com.smartride.smartride.ride.controller;

import com.smartride.smartride.ride.dto.RideRequestDTO;
import com.smartride.smartride.ride.dto.RideResponseDTO;
import com.smartride.smartride.ride.dto.RideStatusUpdateDTO;
import com.smartride.smartride.ride.entity.Ride;
import com.smartride.smartride.ride.dto.RideResponseDTO;
import com.smartride.smartride.ride.service.RideService;
import com.smartride.smartride.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.http.HttpResponse;

@RestController
@RequestMapping("/rides")
@RequiredArgsConstructor
public class RideController {
    private final RideService rideService;

    @PostMapping
    public ResponseEntity<RideResponseDTO> requestRide(
            @Valid @RequestBody RideRequestDTO requestDTO, Authentication authentication){
       User user=(User) authentication.getPrincipal();
       RideResponseDTO ride =rideService.requestRide(requestDTO,user);
       return ResponseEntity.status(HttpStatus.CREATED)
               .body(ride);
    }
    @PatchMapping("/{rideId}/status")
    public ResponseEntity<RideResponseDTO> updateRideStatus(
            @PathVariable Long rideId,
            @Valid @RequestBody RideStatusUpdateDTO request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        RideResponseDTO response =
                rideService.updateRideStatus(
                        rideId,
                        request.getStatus(),
                        user
                );

        return ResponseEntity.ok(response);
    }
}
