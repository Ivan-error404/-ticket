package com.portfolio.ticketflow.comment;

import com.portfolio.ticketflow.comment.dto.CommentResponse;
import com.portfolio.ticketflow.comment.dto.CreateCommentRequest;
import com.portfolio.ticketflow.exception.ResourceNotFoundException;
import com.portfolio.ticketflow.ticket.Ticket;
import com.portfolio.ticketflow.ticket.TicketPriority;
import com.portfolio.ticketflow.ticket.TicketRepository;
import com.portfolio.ticketflow.ticket.TicketStatus;
import com.portfolio.ticketflow.user.Role;
import com.portfolio.ticketflow.user.User;
import com.portfolio.ticketflow.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock private CommentRepository commentRepository;
    @Mock private TicketRepository ticketRepository;
    @Mock private UserRepository userRepository;

    private CommentService commentService;

    private User user;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        commentService = new CommentService(commentRepository, ticketRepository, userRepository);

        user = new User(1L, "John Doe", "john@test.com", "pass", Role.USER, LocalDateTime.now());
        ticket = new Ticket(1L, "Test ticket", "Description", TicketStatus.OPEN,
                TicketPriority.MEDIUM, user, null, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void shouldCreateComment() {
        CreateCommentRequest request = new CreateCommentRequest("This is a comment");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(user));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment c = invocation.getArgument(0);
            c.setId(1L);
            c.setCreatedAt(LocalDateTime.now());
            return c;
        });

        CommentResponse response = commentService.createComment(1L, request, "john@test.com");

        assertThat(response.content()).isEqualTo("This is a comment");
        assertThat(response.authorName()).isEqualTo("John Doe");
        assertThat(response.ticketId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnCommentsForTicket() {
        Comment comment = new Comment(1L, "A comment", ticket, user, LocalDateTime.now());

        when(ticketRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.findByTicketIdOrderByCreatedAtAsc(1L)).thenReturn(List.of(comment));

        List<CommentResponse> comments = commentService.findByTicket(1L);

        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).content()).isEqualTo("A comment");
    }

    @Test
    void shouldThrowWhenTicketNotFound() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.createComment(99L, new CreateCommentRequest("Hi"), "john@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
