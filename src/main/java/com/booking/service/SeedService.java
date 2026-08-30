package com.booking.service;

import com.booking.entity.*;
import com.booking.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SeedService {
	private final UserRepository users;
	private final PasswordEncoder encoder;

	public SeedService(UserRepository users, PasswordEncoder encoder) {
		this.users = users;
		this.encoder = encoder;
	}

	public void seed() {
		if (!users.existsByEmail("admin@example.com"))
			users.save(AppUser.builder().name("Admin").email("admin@example.com").password(encoder.encode("Admin@123"))
					.role(Role.ADMIN).build());
		if (!users.existsByEmail("user@example.com"))
			users.save(AppUser.builder().name("User").email("user@example.com").password(encoder.encode("User@123"))
					.role(Role.USER).build());
	}
}
