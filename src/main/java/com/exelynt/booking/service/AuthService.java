package com.exelynt.booking.service;

import com.exelynt.booking.dto.request.LoginRequest;
import com.exelynt.booking.dto.response.LoginResponse;
import com.exelynt.booking.security.JwtUtil;
import com.exelynt.booking.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        // Throws BadCredentialsException on failure, handled by GlobalExceptionHandler -> 401.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtUtil.generateToken(principal.getUsername(), principal.getRole());

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(principal.getUsername())
                .role(principal.getRole())
                .expiresInMs(jwtUtil.getExpirationMs())
                .build();
    }
}
