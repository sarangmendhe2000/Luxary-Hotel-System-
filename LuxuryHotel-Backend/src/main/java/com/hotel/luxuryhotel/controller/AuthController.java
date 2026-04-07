package com.hotel.luxuryhotel.controller;

import com.hotel.luxuryhotel.dto.AuthRequest;
import com.hotel.luxuryhotel.dto.AuthResponse;
import com.hotel.luxuryhotel.entity.User;
import com.hotel.luxuryhotel.service.AuthService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ✅ Register API
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return authService.register(user);
    }

    // ✅ Login API
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {

        // 🔥 Now service returns TOKEN directly
        String token = authService.login(
                request.getEmail(),
                request.getPassword()
        );

        return new AuthResponse(token);
    }
}