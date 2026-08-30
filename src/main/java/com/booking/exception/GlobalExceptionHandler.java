package com.booking.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(NotFoundException.class)
	ResponseEntity<?> notFound(NotFoundException e) {
		return response(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(BadRequestException.class)
	ResponseEntity<?> badRequest(BadRequestException e) {
		return response(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<?> validation(MethodArgumentNotValidException e) {
		Map<String, String> errors = new LinkedHashMap<>();
		e.getBindingResult().getFieldErrors().forEach(x -> errors.put(x.getField(), x.getDefaultMessage()));
		return ResponseEntity.badRequest().body(Map.of("timestamp", Instant.now(), "status", 400, "errors", errors));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<?> other(Exception e) {
		return response(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");
	}

	private ResponseEntity<?> response(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now(), "status", status.value(), "error",
				status.getReasonPhrase(), "message", message));
	}
}
