package com.smartride.smartride.ride.repository;

import com.smartride.smartride.ride.entity.Ride;
import com.smartride.smartride.ride.enums.RideStatus;
import com.smartride.smartride.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride,Long> {
    List<Ride> findByStatusIn(List<RideStatus> statuses);

    List<Ride> findByDriverAndStatusIn(
            User driver,
            List<RideStatus> statuses
    );
}
