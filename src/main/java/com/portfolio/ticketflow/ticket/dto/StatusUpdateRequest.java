package com.portfolio.ticketflow.ticket.dto;

import com.portfolio.ticketflow.ticket.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Status is required") TicketStatus status) {
}
