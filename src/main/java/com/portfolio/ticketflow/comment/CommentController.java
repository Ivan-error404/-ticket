package com.portfolio.ticketflow.comment;

import com.portfolio.ticketflow.comment.dto.CommentResponse;
import com.portfolio.ticketflow.comment.dto.CreateCommentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long ticketId) {
        return ResponseEntity.ok(commentService.findByTicket(ticketId));
    }

    @PostMapping
    public ResponseEntity<CommentResponse> addComment(@PathVariable Long ticketId,
                                                       @Valid @RequestBody CreateCommentRequest request,
                                                       Authentication authentication) {
        CommentResponse response = commentService.createComment(ticketId, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
