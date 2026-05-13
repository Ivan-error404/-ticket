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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository,
                         CommentRepository commentRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }

    public List<TicketResponse> findAll(TicketStatus status, TicketPriority priority, Long assignedToId) {
        return ticketRepository.findAllFiltered(status, priority, assignedToId).stream()
                .map(this::toResponse)
                .toList();
    }

    public TicketResponse findById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
        return toResponse(ticket);
    }

    public TicketResponse createTicket(CreateTicketRequest request, String userEmail) {
        User creator = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = new Ticket();
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(request.priority() != null ? request.priority() : TicketPriority.MEDIUM);
        ticket.setCreatedBy(creator);

        ticket = ticketRepository.save(ticket);
        return toResponse(ticket);
    }

    public TicketResponse update(Long id, UpdateTicketRequest request) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));

        if (request.title() != null) ticket.setTitle(request.title());
        if (request.description() != null) ticket.setDescription(request.description());
        if (request.priority() != null) ticket.setPriority(request.priority());

        ticket = ticketRepository.save(ticket);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateStatus(Long id, StatusUpdateRequest request, String userEmail) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TicketStatus current = ticket.getStatus();
        TicketStatus target = request.status();

        if (current == TicketStatus.OPEN && target == TicketStatus.IN_PROGRESS) {
            ticket.setStatus(target);
        } else if (current == TicketStatus.IN_PROGRESS && target == TicketStatus.CLOSED) {
            ticket.setStatus(target);
        } else if (current == TicketStatus.CLOSED && target == TicketStatus.OPEN) {
            if (user.getRole() != Role.ADMIN) {
                throw new SecurityException("Only admins can reopen closed tickets");
            }
            ticket.setStatus(target);
        } else {
            throw new IllegalStateException(
                    "Invalid status transition: " + current + " → " + target);
        }

        ticket = ticketRepository.save(ticket);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse assignTicket(Long ticketId, Long agentId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketId));
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + agentId));

        if (agent.getRole() != Role.AGENT && agent.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("User is not an agent or admin");
        }

        ticket.setAssignedTo(agent);
        ticket = ticketRepository.save(ticket);
        return toResponse(ticket);
    }

    public void delete(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ticket not found: " + id);
        }
        ticketRepository.deleteById(id);
    }

    private TicketResponse toResponse(Ticket ticket) {
        String assignedName = null;
        Long assignedId = null;
        if (ticket.getAssignedTo() != null) {
            assignedName = ticket.getAssignedTo().getName();
            assignedId = ticket.getAssignedTo().getId();
        }

        int commentCount = commentRepository.countByTicketId(ticket.getId());

        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCreatedBy().getName(),
                ticket.getCreatedBy().getId(),
                assignedName,
                assignedId,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                commentCount
        );
    }
}
