package com.portfolio.ticketflow.comment.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        String authorName,
        String authorEmail,
        Long ticketId,
        LocalDateTime createdAt) {
}
