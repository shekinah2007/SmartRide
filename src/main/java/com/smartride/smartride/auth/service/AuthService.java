package com.smartride.smartride.auth.service;
import com.smartride.smartride.user.dto.RegisterRequest;
import com.smartride.smartride.user.entity.User;
import com.smartride.smartride.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public final UserRepository userRepository;
    public final PasswordEncoder passwordEncoder;

    AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.passwordEncoder=passwordEncoder;
        this.userRepository=userRepository;
    }

    public void register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new RuntimeException("Email already registered");
        }
        String encodedPassword=passwordEncoder.encode(request.password());
        User user=new User();
        user.setName(request.name());
        user.setRole(request.role());
        user.setEmail(request.email());
        user.setPassword(encodedPassword);

        userRepository.save(user);
    }
}
