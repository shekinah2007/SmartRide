package com.smartride.smartride.auth.service;
import com.smartride.smartride.auth.dto.LoginRequest;
import com.smartride.smartride.auth.jwt.JwtService;
import com.smartride.smartride.user.dto.RegisterRequest;
import com.smartride.smartride.user.entity.User;
import com.smartride.smartride.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    public final UserRepository userRepository;
    public final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder,JwtService jwtService){
        this.passwordEncoder=passwordEncoder;
        this.userRepository=userRepository;
        this.jwtService=jwtService;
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
    public String login(LoginRequest loginRequest){
        User user=userRepository.findByEmail(loginRequest.email()).orElseThrow(()->
                new RuntimeException("invalid email or password")
        );
        if(!passwordEncoder.matches(loginRequest.password(), user.getPassword())){
            throw new RuntimeException("invalid email or password");
        }
        return jwtService.generateToken(user);
    }
}
