package com.smartride.smartride.driver.service;

import com.smartride.smartride.ride.dto.DriverLocationDTO;
import com.smartride.smartride.routing.service.RouteService;
import com.smartride.smartride.user.entity.User;
import com.smartride.smartride.user.enums.Role;
import com.smartride.smartride.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {
    private final UserRepository userRepository;
    private final RouteService routeService;

    public void updateDriverLoaction(DriverLocationDTO request, User driver){
        driver.setCurrentLongitude(request.getLongitude());
        driver.setCurrentLatitude(request.getLatitude());
        driver.setAvailable(request.getAvailable());
        userRepository.save(driver);
    }
    public User findNearestDriver(Double pickupLatitude,Double pickupLongitude){
        List<User> availableDrivers=userRepository.findByRoleAndAvailableTrue(Role.DRIVER);

        return availableDrivers.stream()
                .filter(driver->driver.getCurrentLatitude()!=null&&driver.getCurrentLongitude()!=null)
                .min(Comparator.comparingDouble(driver->routeService.calculateDistance(pickupLatitude,
                        pickupLongitude, driver.getCurrentLatitude(),driver.getCurrentLongitude())))
                .orElse(null);

    }

}
