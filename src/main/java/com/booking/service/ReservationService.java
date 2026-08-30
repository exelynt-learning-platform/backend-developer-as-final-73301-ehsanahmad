package com.booking.service;

import com.booking.dto.ReservationRequest;
import com.booking.entity.*;
import com.booking.exception.*;
import com.booking.repository.*;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ReservationService {
	private final ReservationRepository reservations;
	private final ResourceRepository resources;
	private final UserRepository users;

	public ReservationService(ReservationRepository reservations, ResourceRepository resources, UserRepository users) {
		this.reservations = reservations;
		this.resources = resources;
		this.users = users;
	}

	private AppUser current(String email) {
		return users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
	}

	public Reservation create(ReservationRequest r, String email) {
		if (!r.endTime().isAfter(r.startTime()))
			throw new BadRequestException("End time must be after start time");
		Resource resource = resources.findById(r.resourceId())
				.orElseThrow(() -> new NotFoundException("Resource not found"));
		return reservations.save(Reservation.builder().resource(resource).user(current(email)).startTime(r.startTime())
				.endTime(r.endTime()).price(r.price())
				.status(r.status() == null ? ReservationStatus.PENDING : r.status()).build());
	}

	public Page<Reservation> list(String email, boolean admin, ReservationStatus status, BigDecimal minPrice,
			BigDecimal maxPrice, int page, int size, String sort) {
		Specification<Reservation> spec = Specification.where(null);
		if (!admin)
			spec = spec.and((root, q, cb) -> cb.equal(root.get("user").get("email"), email));
		if (status != null)
			spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
		if (minPrice != null)
			spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
		if (maxPrice != null)
			spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
		return reservations.findAll(spec,
				PageRequest.of(page, size, Sort.by(sort == null || sort.isBlank() ? "id" : sort)));
	}

	public Reservation get(Long id, String email, boolean admin) {
		Reservation r = reservations.findById(id).orElseThrow(() -> new NotFoundException("Reservation not found"));
		if (!admin && !r.getUser().getEmail().equals(email))
			throw new BadRequestException("Access denied");
		return r;
	}

	public Reservation update(Long id, ReservationRequest req, String email, boolean admin) {
		Reservation r = get(id, email, admin);
		if (!admin)
			throw new BadRequestException("Only ADMIN can update reservations");
		if (!req.endTime().isAfter(req.startTime()))
			throw new BadRequestException("End time must be after start time");
		r.setResource(
				resources.findById(req.resourceId()).orElseThrow(() -> new NotFoundException("Resource not found")));
		r.setStartTime(req.startTime());
		r.setEndTime(req.endTime());
		r.setPrice(req.price());
		if (req.status() != null)
			r.setStatus(req.status());
		return reservations.save(r);
	}

	public void delete(Long id, String email, boolean admin) {
		Reservation r = get(id, email, admin);
		reservations.delete(r);
	}
}
