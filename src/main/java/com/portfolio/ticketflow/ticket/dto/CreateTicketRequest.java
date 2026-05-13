package com.portfolio.ticketflow.ticket.dto;

import com.portfolio.ticketflow.ticket.TicketPriority;
import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(
        @NotBlank(message = "Title is required") String title,
        String description,
        TicketPriority priority) {
}
