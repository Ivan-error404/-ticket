package com.portfolio.ticketflow.comment;

import com.portfolio.ticketflow.comment.dto.CommentResponse;
import com.portfolio.ticketflow.comment.dto.CreateCommentRequest;
import com.portfolio.ticketflow.exception.ResourceNotFoundException;
import com.portfolio.ticketflow.ticket.Ticket;
import com.portfolio.ticketflow.ticket.TicketRepository;
import com.portfolio.ticketflow.user.User;
import com.portfolio.ticketflow.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, TicketRepository ticketRepository,
                          UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public List<CommentResponse> findByTicket(Long ticketId) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket not found: " + ticketId);
        }
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(this::toResponse)
                .toList();
    }

    public CommentResponse createComment(Long ticketId, CreateCommentRequest request, String userEmail) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketId));
        User author = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment comment = new Comment();
        comment.setContent(request.content());
        comment.setTicket(ticket);
        comment.setAuthor(author);

        comment = commentRepository.save(comment);
        return toResponse(comment);
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getName(),
                comment.getAuthor().getEmail(),
                comment.getTicket().getId(),
                comment.getCreatedAt()
        );
    }
}
