package com.ticketing.auth.controller;

import com.ticketing.auth.dto.AuthRequest;
import com.ticketing.auth.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    // 🔥 INJECTION — TANPA INI, LU AKAN ERROR LAGI
    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {

       if (request.getUsername() != null && request.getPassword() != null) {

        String token = jwtUtil.generateToken(request.getUsername());

        return ResponseEntity.ok(Map.of(
                "message", "Login berhasil",
                "token", token
        ));
    
        }

        return ResponseEntity.badRequest().body("Login gagal");
    }

    @PostMapping("/logout")
    public String logout() {
        return "Logout sukses";
    }
}
