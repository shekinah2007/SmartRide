package com.smartride.smartride.user.repository;
import com.smartride.smartride.user.entity.User;
import com.smartride.smartride.user.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRoleAndAvailableTrue(Role role);
}
