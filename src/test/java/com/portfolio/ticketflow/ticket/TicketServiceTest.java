package com.portfolio.ticketflow.ticket;

import com.portfolio.ticketflow.comment.CommentRepository;
import com.portfolio.ticketflow.exception.ResourceNotFoundException;
import com.portfolio.ticketflow.ticket.dto.CreateTicketRequest;
import com.portfolio.ticketflow.ticket.dto.StatusUpdateRequest;
import com.portfolio.ticketflow.ticket.dto.TicketResponse;
import com.portfolio.ticketflow.ticket.dto.UpdateTicketRequest;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private UserRepository userRepository;
    @Mock private CommentRepository commentRepository;

    private TicketService ticketService;

    private User user;
    private User agent;
    private User admin;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(ticketRepository, userRepository, commentRepository);

        user = new User(1L, "John Doe", "john@test.com", "pass", Role.USER, LocalDateTime.now());
        agent = new User(2L, "Alice Agent", "alice@test.com", "pass", Role.AGENT, LocalDateTime.now());
        admin = new User(3L, "Admin", "admin@test.com", "pass", Role.ADMIN, LocalDateTime.now());
    }

    @Test
    void shouldCreateTicket() {
        CreateTicketRequest request = new CreateTicketRequest("Test title", "Test description", TicketPriority.HIGH);

        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(user));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId(1L);
            t.setCreatedAt(LocalDateTime.now());
            t.setUpdatedAt(LocalDateTime.now());
            return t;
        });
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        TicketResponse response = ticketService.createTicket(request, "john@test.com");

        assertThat(response.title()).isEqualTo("Test title");
        assertThat(response.description()).isEqualTo("Test description");
        assertThat(response.status()).isEqualTo(TicketStatus.OPEN);
        assertThat(response.priority()).isEqualTo(TicketPriority.HIGH);
        assertThat(response.createdBy()).isEqualTo("John Doe");
    }

    @Test
    void shouldTransitionFromOpenToInProgress() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.OPEN, TicketPriority.MEDIUM,
                user, null, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(agent));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.IN_PROGRESS);
        TicketResponse response = ticketService.updateStatus(1L, request, "alice@test.com");

        assertThat(response.status()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    void shouldTransitionFromInProgressToClosed() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.IN_PROGRESS, TicketPriority.MEDIUM,
                user, agent, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(agent));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.CLOSED);
        TicketResponse response = ticketService.updateStatus(1L, request, "alice@test.com");

        assertThat(response.status()).isEqualTo(TicketStatus.CLOSED);
    }

    @Test
    void shouldRejectInvalidTransition() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.OPEN, TicketPriority.MEDIUM,
                user, null, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(agent));

        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.CLOSED);
        assertThatThrownBy(() -> ticketService.updateStatus(1L, request, "alice@test.com"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void onlyAdminCanReopenClosedTicket() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.CLOSED, TicketPriority.MEDIUM,
                user, agent, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(agent));

        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.OPEN);
        assertThatThrownBy(() -> ticketService.updateStatus(1L, request, "alice@test.com"))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void adminCanReopenClosedTicket() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.CLOSED, TicketPriority.MEDIUM,
                user, agent, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(admin));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        StatusUpdateRequest request = new StatusUpdateRequest(TicketStatus.OPEN);
        TicketResponse response = ticketService.updateStatus(1L, request, "admin@test.com");

        assertThat(response.status()).isEqualTo(TicketStatus.OPEN);
    }

    @Test
    void shouldUpdateTicketFields() {
        Ticket ticket = new Ticket(1L, "Old title", "Old desc", TicketStatus.OPEN, TicketPriority.LOW,
                user, null, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        UpdateTicketRequest request = new UpdateTicketRequest("New title", null, TicketPriority.HIGH);
        TicketResponse response = ticketService.update(1L, request);

        assertThat(response.title()).isEqualTo("New title");
        assertThat(response.description()).isEqualTo("Old desc");
        assertThat(response.priority()).isEqualTo(TicketPriority.HIGH);
    }

    @Test
    void shouldAssignTicketToAgent() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.OPEN, TicketPriority.MEDIUM,
                user, null, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(2L)).thenReturn(Optional.of(agent));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        TicketResponse response = ticketService.assignTicket(1L, 2L);

        assertThat(response.assignedTo()).isEqualTo("Alice Agent");
        assertThat(response.assignedToId()).isEqualTo(2L);
    }

    @Test
    void shouldDeleteTicket() {
        when(ticketRepository.existsById(1L)).thenReturn(true);

        ticketService.delete(1L);

        verify(ticketRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenTicketNotFound() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldFilterTickets() {
        Ticket ticket = new Ticket(1L, "Title", "Desc", TicketStatus.OPEN, TicketPriority.HIGH,
                user, agent, LocalDateTime.now(), LocalDateTime.now());

        when(ticketRepository.findAllFiltered(TicketStatus.OPEN, TicketPriority.HIGH, 2L))
                .thenReturn(List.of(ticket));
        when(commentRepository.countByTicketId(1L)).thenReturn(0);

        List<TicketResponse> results = ticketService.findAll(TicketStatus.OPEN, TicketPriority.HIGH, 2L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status()).isEqualTo(TicketStatus.OPEN);
    }
}
