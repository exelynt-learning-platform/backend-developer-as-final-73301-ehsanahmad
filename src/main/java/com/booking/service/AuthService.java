package com.booking.service;

import com.booking.dto.*;
import com.booking.entity.*;
import com.booking.exception.BadRequestException;
import com.booking.repository.UserRepository;
import com.booking.security.JwtService;

import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
	private final UserRepository users;
	private final PasswordEncoder encoder;
	private final AuthenticationManager authManager;
	private final JwtService jwt;

	public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authManager,
			JwtService jwt) {
		this.users = users;
		this.encoder = encoder;
		this.authManager = authManager;
		this.jwt = jwt;
	}

	public void register(RegisterRequest r) {
		if (users.existsByEmail(r.email()))
			throw new BadRequestException("Email already exists");
		users.save(AppUser.builder().name(r.name()).email(r.email()).password(encoder.encode(r.password()))
				.role(Role.USER).build());
	}

	public AuthResponse login(LoginRequest r) {
		authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
		AppUser user = users.findByEmail(r.email()).orElseThrow();
		return new AuthResponse(jwt.generateToken(user.getEmail(), user.getRole().name()), "Bearer",
				user.getRole().name());
	}
}
