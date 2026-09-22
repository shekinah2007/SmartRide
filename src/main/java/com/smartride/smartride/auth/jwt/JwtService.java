package com.smartride.smartride.auth.jwt;

import com.smartride.smartride.auth.security.CustomUserDetails;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.util.Date;
import com.smartride.smartride.user.entity.User;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;


@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationTime;

    JwtService(@Value("${jwt.secret}") String secret,
               @Value("${jwt.expiration}") long expirationTime){
        this.secretKey= Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationTime=expirationTime;
    }

    public String generateToken(User user){
        Date now=new Date();

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role",user.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime()+expirationTime))
                .signWith(secretKey)
                .compact();
    }
    public String extractUsername(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    public boolean isTokenValid(String token, UserDetails userDetails){
        try{
            String username=extractUsername(token);
            return username.equals(userDetails.getUsername());
        }
        catch(Exception e){
            return false;
        }
    }
}
