package com.booking.controller;

import com.booking.dto.*;
import com.booking.service.AuthService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController 
{
    private final AuthService service;
    
   

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r) {
        service.register(r); 
        return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("message", "User registered"));
    }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) { 
    	return service.login(r); 
    	}
}
