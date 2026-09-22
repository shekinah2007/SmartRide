package com.smartride.smartride.driver.controller;

import com.smartride.smartride.driver.service.DriverService;
import com.smartride.smartride.ride.dto.DriverLocationDTO;
import com.smartride.smartride.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {
    private final DriverService driverService;

    @PutMapping("/location")
    public ResponseEntity<String> updateLocation(
            @Valid @RequestBody DriverLocationDTO request,
            Authentication authentication
    ){
        User driver=(User)authentication.getPrincipal();
        driverService.updateDriverLoaction(request,driver);

        return ResponseEntity.status(HttpStatus.OK)
                .body("Driver location updated successfully");
    }

}
