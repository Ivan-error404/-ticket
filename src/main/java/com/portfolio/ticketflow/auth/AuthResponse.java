package com.portfolio.ticketflow.auth;

import com.portfolio.ticketflow.user.Role;

public record AuthResponse(
        String token,
        String email,
        String name,
        Role role) {
}
