package com.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "resource_id")
	private Resource resource;

	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id")
	private AppUser user;

	private LocalDateTime startTime;
	private LocalDateTime endTime;

	@Column(precision = 12, scale = 2)
	private BigDecimal price;

	@Enumerated(EnumType.STRING)
	private ReservationStatus status = ReservationStatus.PENDING;
}
