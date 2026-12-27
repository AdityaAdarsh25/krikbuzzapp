package com.example.AIOpen.Krikbuzz.auth.controller;

import com.example.AIOpen.Krikbuzz.auth.dto.AuthResponse;
import com.example.AIOpen.Krikbuzz.auth.dto.SignInRequest;
import com.example.AIOpen.Krikbuzz.auth.dto.SignUpRequest;
import com.example.AIOpen.Krikbuzz.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignUpRequest req) {
        return ResponseEntity.ok(authService.registerUser(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody SignInRequest req) {
        return ResponseEntity.ok(authService.authenticate(req));
    }
}
