package com.booking.controller;

import com.booking.dto.ReservationRequest;
import com.booking.entity.*;
import com.booking.service.ReservationService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/reservations")
@AllArgsConstructor
public class ReservationController {
	
	private final ReservationService service;



	private boolean admin(Authentication a) {
		return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
	}

	@PostMapping
	public ResponseEntity<Reservation> create(@Valid @RequestBody ReservationRequest r, Authentication a) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r, a.getName()));
	}

	@GetMapping
	public Page<Reservation> all(Authentication a, @RequestParam(required = false) ReservationStatus status,
			@RequestParam(required = false) BigDecimal minPrice, @RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String sort) {
		return service.list(a.getName(), admin(a), status, minPrice, maxPrice, page, size, sort);
	}

	@GetMapping("/{id}")
	public Reservation get(@PathVariable Long id, Authentication a) {
		return service.get(id, a.getName(), admin(a));
	}

	@PutMapping("/{id}")
	public Reservation update(@PathVariable Long id, @Valid @RequestBody ReservationRequest r, Authentication a) {
		return service.update(id, r, a.getName(), admin(a));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id, Authentication a) {
		service.delete(id, a.getName(), admin(a));
		return ResponseEntity.noContent().build();
	}
}
