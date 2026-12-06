package com.lenskart.clone.user.service;

import com.lenskart.clone.user.config.ApiException;
import com.lenskart.clone.user.dto.AuthResponse;
import com.lenskart.clone.user.dto.LoginRequest;
import com.lenskart.clone.user.dto.SignupRequest;
import com.lenskart.clone.user.dto.UserDto;
import com.lenskart.clone.user.entity.User;
import com.lenskart.clone.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (request == null || isBlank(request.name()) || isBlank(request.password())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name and password are required");
        }
        String email = normalize(request.email());
        String phone = normalize(request.phone());
        if (email == null && phone == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email or phone is required");
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new ApiException(HttpStatus.CONFLICT, "Phone is already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), UserDto.from(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        if (request == null || isBlank(request.identifier()) || isBlank(request.password())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Identifier and password are required");
        }
        String identifier = request.identifier().trim();
        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return new AuthResponse(jwtService.generateToken(user), UserDto.from(user));
    }

    private static String normalize(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
