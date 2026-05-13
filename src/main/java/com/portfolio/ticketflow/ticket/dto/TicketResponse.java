package com.portfolio.ticketflow.ticket.dto;

import com.portfolio.ticketflow.ticket.TicketPriority;
import com.portfolio.ticketflow.ticket.TicketStatus;

import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        String createdBy,
        Long createdById,
        String assignedTo,
        Long assignedToId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        int commentCount) {
}
