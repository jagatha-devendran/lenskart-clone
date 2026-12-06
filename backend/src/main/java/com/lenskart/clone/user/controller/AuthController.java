package com.lenskart.clone.user.controller;

import com.lenskart.clone.user.dto.AuthResponse;
import com.lenskart.clone.user.dto.LoginRequest;
import com.lenskart.clone.user.dto.SignupRequest;
import com.lenskart.clone.user.dto.UserDto;
import com.lenskart.clone.user.service.AuthService;
import com.lenskart.clone.user.service.AuthenticatedUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final AuthenticatedUserService authenticatedUserService;

    public AuthController(AuthService authService, AuthenticatedUserService authenticatedUserService) {
        this.authService = authService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/auth/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/users/me")
    public ResponseEntity<UserDto> me() {
        return ResponseEntity.ok(UserDto.from(authenticatedUserService.requireCurrentUser()));
    }
}
