package com.booking.controller;

import com.booking.dto.ResourceRequest;
import com.booking.entity.Resource;
import com.booking.service.ResourceService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resources")
@AllArgsConstructor
public class ResourceController 
{
	private final ResourceService service;


	@GetMapping
	public Page<Resource> all(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String sort) {
		return service.all(page, size, sort);
	}

	@GetMapping("/{id}")
	public Resource get(@PathVariable Long id) {
		return service.get(id);
	}

	@PostMapping
	public ResponseEntity<Resource> create(@Valid @RequestBody ResourceRequest r) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
	}

	@PutMapping("/{id}")
	public Resource update(@PathVariable Long id, @Valid @RequestBody ResourceRequest r) {
		return service.update(id, r);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}
}
