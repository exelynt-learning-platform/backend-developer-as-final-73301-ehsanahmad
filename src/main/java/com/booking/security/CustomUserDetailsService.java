package com.booking.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.booking.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository users;

	public CustomUserDetailsService(UserRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		var u = users.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
		return User.withUsername(u.getEmail()).password(u.getPassword())
				.authorities(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())).build();
	}
}
