package com.portfolio.ticketflow.config;

import com.portfolio.ticketflow.comment.Comment;
import com.portfolio.ticketflow.comment.CommentRepository;
import com.portfolio.ticketflow.ticket.Ticket;
import com.portfolio.ticketflow.ticket.TicketPriority;
import com.portfolio.ticketflow.ticket.TicketRepository;
import com.portfolio.ticketflow.ticket.TicketStatus;
import com.portfolio.ticketflow.user.Role;
import com.portfolio.ticketflow.user.User;
import com.portfolio.ticketflow.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, TicketRepository ticketRepository,
                      CommentRepository commentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data, skipping seed");
            return;
        }

        log.info("Seeding database with initial data...");

        User admin = createUser("Admin", "admin@ticketflow.com", "admin123", Role.ADMIN);
        User agent = createUser("Alice Agent", "agent@ticketflow.com", "agent123", Role.AGENT);
        User user1 = createUser("John Doe", "john@example.com", "user123", Role.USER);
        User user2 = createUser("Jane Smith", "jane@example.com", "user123", Role.USER);

        Ticket t1 = createTicket("Cannot access company email",
                "Getting 403 error when trying to log in to Outlook. This started after the IT update yesterday.",
                TicketStatus.OPEN, TicketPriority.HIGH, user1, agent);

        Ticket t2 = createTicket("Password reset not working",
                "The reset password link expires within 30 seconds. Can we extend the timeout?",
                TicketStatus.IN_PROGRESS, TicketPriority.MEDIUM, user2, agent);

        Ticket t3 = createTicket("VPN connection issues",
                "Unable to connect to VPN since the latest client update. Error code: VPN-103",
                TicketStatus.OPEN, TicketPriority.CRITICAL, user1, null);

        Ticket t4 = createTicket("New laptop request",
                "Need a new development laptop. Current one is 5 years old and extremely slow.",
                TicketStatus.CLOSED, TicketPriority.LOW, user2, agent);

        Ticket t5 = createTicket("Printer not responding",
                "The printer on floor 3 is not responding to any print jobs. Already tried restarting.",
                TicketStatus.OPEN, TicketPriority.MEDIUM, user1, null);

        createComment(t1, admin, "We are looking into this issue. Can you provide your employee ID?");
        createComment(t2, agent, "I've increased the timeout to 5 minutes. Please try again.");
        createComment(t2, user2, "It works now, thank you!");
        createComment(t4, agent, "Request approved. New laptop will be shipped within 3 business days.");

        log.info("Seed complete: {} users, {} tickets, {} comments",
                userRepository.count(), ticketRepository.count(), commentRepository.count());
    }

    private User createUser(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Ticket createTicket(String title, String description, TicketStatus status,
                                TicketPriority priority, User creator, User assignee) {
        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setStatus(status);
        ticket.setPriority(priority);
        ticket.setCreatedBy(creator);
        ticket.setAssignedTo(assignee);
        return ticketRepository.save(ticket);
    }

    private void createComment(Ticket ticket, User author, String content) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setTicket(ticket);
        comment.setAuthor(author);
        commentRepository.save(comment);
    }
}
