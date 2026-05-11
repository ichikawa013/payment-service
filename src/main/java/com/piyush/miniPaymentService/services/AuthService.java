package com.piyush.miniPaymentService.services;

import com.piyush.miniPaymentService.dto.requests.LoginRequest;
import com.piyush.miniPaymentService.dto.responses.AuthResponse;
import com.piyush.miniPaymentService.exception.BadRequestHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AuthService {
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;

    @Value("${security.jwt.refresh-expiration}")
    private long refreshExpiration;

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    public AuthResponse login(LoginRequest request){
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        redisTemplate.opsForValue().set(
                "refresh_token:" + userDetails.getUsername(),
                refreshToken,
                refreshExpiration,
                TimeUnit.MILLISECONDS
        );

        log.info("Login with username {}" , userDetails.getUsername());
        return new AuthResponse(accessToken, refreshToken, jwtExpiration, "Bearer");
    }

    public AuthResponse refresh(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);

        String storedToken = redisTemplate.opsForValue()
                .get("refresh_token:" + username);

        if(storedToken == null) {
            throw new BadRequestHandler("Session Expired, please login again");
        }

        if (!storedToken.equals(refreshToken)){
            throw new BadRequestHandler("Invalid refresh token");
        }

        UserDetails userDetails = customUserDetailsService
                .loadUserByUsername(username);

        if(!jwtService.isTokenValid(refreshToken,userDetails)) {
            redisTemplate.delete("refresh_token:" + username);
            throw new BadRequestHandler("Refresh token expired, please login again");
        }

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        log.info("token refreshed of {}" , username);
        return new AuthResponse(newAccessToken, null, jwtExpiration, "Bearer");
    }

    public void logout(String username) {
        redisTemplate.delete("refresh_token:" + username);
        log.info("logout id {}", username);
        return;

    }
}
