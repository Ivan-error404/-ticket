package com.portfolio.ticketflow.user.dto;

import com.portfolio.ticketflow.user.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        LocalDateTime createdAt) {
}
