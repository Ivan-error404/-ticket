package com.portfolio.ticketflow.ticket.dto;

import com.portfolio.ticketflow.ticket.TicketPriority;

public record UpdateTicketRequest(
        String title,
        String description,
        TicketPriority priority) {
}
