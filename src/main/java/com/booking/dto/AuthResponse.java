package com.booking.dto;

public record AuthResponse(String token, String tokenType, String role) 
{
}
