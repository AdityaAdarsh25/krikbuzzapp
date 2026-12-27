package com.example.AIOpen.Krikbuzz.auth.service;


import com.example.AIOpen.Krikbuzz.auth.dto.AuthResponse;
import com.example.AIOpen.Krikbuzz.auth.dto.SignInRequest;
import com.example.AIOpen.Krikbuzz.auth.dto.SignUpRequest;
import com.example.AIOpen.Krikbuzz.auth.dto.UserResponse;
import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@RequiredArgsConstructor
@Transactional
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse registerUser(SignUpRequest req) {
        if (userRepository.existsByEmail(req.getEmail().trim().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();


        User saved = userRepository.save(user);

        String token = jwtService.generateToken(saved);

        return new AuthResponse(token, new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getRole()));
    }
    public AuthResponse authenticate(SignInRequest req) {
        String email = req.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(token,
                new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }

}
