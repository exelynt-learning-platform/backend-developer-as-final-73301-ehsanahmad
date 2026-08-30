package com.exelynt.booking.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {

    @NotNull(message = "Resource id is required")
    private Long resourceId;

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    private LocalDateTime endTime;

    /**
     * Cross-field validation: Bean Validation runs any boolean-returning
     * method annotated with @AssertTrue whose name starts with "is".
     * Guards against endTime <= startTime, which would otherwise let a
     * negative/zero-duration reservation reach the service layer.
     */
    @AssertTrue(message = "End time must be after start time")
    public boolean isTimeRangeValid() {
        if (startTime == null || endTime == null) {
            return true; // let @NotNull report the real problem
        }
        return endTime.isAfter(startTime);
    }
}
