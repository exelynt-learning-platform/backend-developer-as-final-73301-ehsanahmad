package com.booking.dto;

import jakarta.validation.constraints.NotBlank;

public record ResourceRequest(@NotBlank String name, String type, String description, Boolean available) {
}
