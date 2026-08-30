package com.booking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.booking.entity.ReservationStatus;

public record ReservationRequest(@NotNull Long resourceId, @NotNull @FutureOrPresent LocalDateTime startTime,
		@NotNull @Future LocalDateTime endTime, @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
		ReservationStatus status) {
}
