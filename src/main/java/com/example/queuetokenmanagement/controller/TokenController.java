package com.example.queuetokenmanagement.controller;

import com.example.queuetokenmanagement.dto.ApiResponse;
import com.example.queuetokenmanagement.dto.TokenBookingRequest;
import com.example.queuetokenmanagement.model.Token;
import com.example.queuetokenmanagement.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Token Controller - Handles token booking and queue management operations
 */
@RestController
@RequestMapping("/tokens")
@CrossOrigin(origins = "*")
public class TokenController {

    @Autowired
    private TokenService tokenService;

    /**
     * Book a new token
     */
    @PostMapping("/book")
    public ResponseEntity<?> bookToken(@Valid @RequestBody TokenBookingRequest request) {
        try {
            // For now, using a default user ID (1) - in a real app, you'd get this from the authenticated user
            Long userId = 1L;
            Token token = tokenService.bookToken(
                userId,
                request.getVenueId(),
                request.getBookingDate(),
                request.getBookingTime(),
                request.getNotes()
            );
            return ResponseEntity.ok(ApiResponse.success("Token booked successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all tokens (Admin/Venue Admin only)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ROOT_ADMIN', 'VENUE_ADMIN')")
    public ResponseEntity<?> getAllTokens() {
        List<Token> tokens = tokenService.getAllTokens();
        return ResponseEntity.ok(ApiResponse.success("Tokens retrieved successfully", tokens));
    }

    /**
     * Get token by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTokenById(@PathVariable Long id) {
        try {
            Token token = tokenService.findById(id).orElseThrow(() -> 
                new RuntimeException("Token not found"));
            return ResponseEntity.ok(ApiResponse.success("Token retrieved successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get token by token number
     */
    @GetMapping("/number/{tokenNumber}")
    public ResponseEntity<?> getTokenByNumber(@PathVariable String tokenNumber) {
        try {
            Token token = tokenService.findByTokenNumber(tokenNumber).orElseThrow(() -> 
                new RuntimeException("Token not found"));
            return ResponseEntity.ok(ApiResponse.success("Token retrieved successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get tokens by user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getTokensByUser(@PathVariable Long userId) {
        List<Token> tokens = tokenService.getTokensByUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User tokens retrieved successfully", tokens));
    }

    /**
     * Get tokens by venue
     */
    @GetMapping("/venue/{venueId}")
    public ResponseEntity<?> getTokensByVenue(@PathVariable Long venueId) {
        List<Token> tokens = tokenService.getTokensByVenue(venueId);
        return ResponseEntity.ok(ApiResponse.success("Venue tokens retrieved successfully", tokens));
    }

    /**
     * Get tokens by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getTokensByStatus(@PathVariable String status) {
        try {
            List<Token> tokens = tokenService.getTokensByStatus(Token.TokenStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(ApiResponse.success("Tokens retrieved successfully", tokens));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get today's tokens for a venue
     */
    @GetMapping("/venue/{venueId}/today")
    public ResponseEntity<?> getTodayTokensByVenue(@PathVariable Long venueId) {
        List<Token> tokens = tokenService.getTodayTokensByVenue(venueId);
        return ResponseEntity.ok(ApiResponse.success("Today's tokens retrieved successfully", tokens));
    }

    /**
     * Get next token in queue for a venue
     */
    @GetMapping("/venue/{venueId}/next")
    public ResponseEntity<?> getNextTokenInQueue(@PathVariable Long venueId) {
        try {
            Token token = tokenService.getNextTokenInQueue(venueId, LocalDate.now()).orElseThrow(() -> 
                new RuntimeException("No tokens in queue"));
            return ResponseEntity.ok(ApiResponse.success("Next token retrieved successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get pending tokens for a venue
     */
    @GetMapping("/venue/{venueId}/pending")
    public ResponseEntity<?> getPendingTokensByVenue(@PathVariable Long venueId) {
        List<Token> tokens = tokenService.getPendingTokensByVenue(venueId, LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success("Pending tokens retrieved successfully", tokens));
    }

    /**
     * Update token status (Venue Admin only)
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('VENUE_ADMIN')")
    public ResponseEntity<?> updateTokenStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Token token = tokenService.updateTokenStatus(id, Token.TokenStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(ApiResponse.success("Token status updated successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Start token (mark as in progress)
     */
    @PutMapping("/{id}/start")
    @PreAuthorize("hasRole('VENUE_ADMIN')")
    public ResponseEntity<?> startToken(@PathVariable Long id) {
        try {
            Token token = tokenService.startToken(id);
            return ResponseEntity.ok(ApiResponse.success("Token started successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Complete token
     */
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('VENUE_ADMIN')")
    public ResponseEntity<?> completeToken(@PathVariable Long id) {
        try {
            Token token = tokenService.completeToken(id);
            return ResponseEntity.ok(ApiResponse.success("Token completed successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Cancel token
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelToken(@PathVariable Long id) {
        try {
            Token token = tokenService.cancelToken(id);
            return ResponseEntity.ok(ApiResponse.success("Token cancelled successfully", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Mark token as no show
     */
    @PutMapping("/{id}/no-show")
    @PreAuthorize("hasRole('VENUE_ADMIN')")
    public ResponseEntity<?> markTokenAsNoShow(@PathVariable Long id) {
        try {
            Token token = tokenService.markTokenAsNoShow(id);
            return ResponseEntity.ok(ApiResponse.success("Token marked as no show", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get queue position for a token
     */
    @GetMapping("/queue-position")
    public ResponseEntity<?> getQueuePosition(@RequestParam Long venueId, 
                                             @RequestParam String date,
                                             @RequestParam String time) {
        try {
            LocalDate bookingDate = LocalDate.parse(date);
            long position = tokenService.getQueuePosition(venueId, bookingDate, 
                java.time.LocalTime.parse(time));
            return ResponseEntity.ok(ApiResponse.success("Queue position retrieved", position));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Check if user has active token
     */
    @GetMapping("/check-active")
    public ResponseEntity<?> checkActiveToken(@RequestParam Long userId,
                                             @RequestParam Long venueId,
                                             @RequestParam String date) {
        try {
            LocalDate bookingDate = LocalDate.parse(date);
            boolean hasActive = tokenService.hasActiveToken(userId, venueId, bookingDate);
            return ResponseEntity.ok(ApiResponse.success("Active token check completed", hasActive));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get token statistics (Admin/Venue Admin only)
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ROOT_ADMIN', 'VENUE_ADMIN')")
    public ResponseEntity<?> getTokenStats() {
        long totalTokens = tokenService.getTotalTokens();
        long pendingTokens = tokenService.getTokensCountByStatus(Token.TokenStatus.PENDING);
        long inProgressTokens = tokenService.getTokensCountByStatus(Token.TokenStatus.IN_PROGRESS);
        long completedTokens = tokenService.getTokensCountByStatus(Token.TokenStatus.COMPLETED);

        return ResponseEntity.ok(ApiResponse.success("Token statistics", 
            new TokenStats(totalTokens, pendingTokens, inProgressTokens, completedTokens)));
    }

    // Inner class for token statistics
    public static class TokenStats {
        private long totalTokens;
        private long pendingTokens;
        private long inProgressTokens;
        private long completedTokens;

        public TokenStats(long totalTokens, long pendingTokens, long inProgressTokens, long completedTokens) {
            this.totalTokens = totalTokens;
            this.pendingTokens = pendingTokens;
            this.inProgressTokens = inProgressTokens;
            this.completedTokens = completedTokens;
        }

        // Getters
        public long getTotalTokens() { return totalTokens; }
        public long getPendingTokens() { return pendingTokens; }
        public long getInProgressTokens() { return inProgressTokens; }
        public long getCompletedTokens() { return completedTokens; }
    }
}
