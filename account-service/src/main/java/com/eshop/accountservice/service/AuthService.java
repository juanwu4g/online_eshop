package com.eshop.accountservice.service;

import com.eshop.accountservice.dto.*;
import com.eshop.accountservice.entity.User;
import com.eshop.accountservice.repository.UserRepository;
import com.eshop.shared.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    @Value("${jwt.expiration-hours:24}")
    private long jwtExpirationHours;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("User with email " + request.getEmail() + " already exists");
        }
        
        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setShippingAddress(request.getShippingAddress());
        user.setBillingAddress(request.getBillingAddress());
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());
        
        return new RegisterResponse(savedUser.getId());
    }

    public LoginResponse login(LoginRequest request) {
        log.info("User login attempt for email: {}", request.getEmail());
        
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                List.of("USER") // Default role
        );
        
        log.info("User logged in successfully: {}", user.getEmail());
        return new LoginResponse(token, jwtExpirationHours);
    }

    public UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(java.util.UUID.fromString(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        return convertToUserResponse(user);
    }

    @Transactional
    public UserResponse updateUserProfile(String userId, UserResponse updateRequest) {
        User user = userRepository.findById(java.util.UUID.fromString(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Update fields (email cannot be changed for security)
        user.setFullName(updateRequest.getFullName());
        user.setShippingAddress(updateRequest.getShippingAddress());
        user.setBillingAddress(updateRequest.getBillingAddress());
        
        User savedUser = userRepository.save(user);
        log.info("User profile updated: {}", user.getEmail());
        
        return convertToUserResponse(savedUser);
    }

    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setShippingAddress(user.getShippingAddress());
        response.setBillingAddress(user.getBillingAddress());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}