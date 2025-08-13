package com.example.queuetokenmanagement.controller;

import com.example.queuetokenmanagement.dto.ApiResponse;
import com.example.queuetokenmanagement.dto.UserRegistrationRequest;
import com.example.queuetokenmanagement.model.User;
import com.example.queuetokenmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Controller - Handles user management operations
 */
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentUserProfile() {
        try {
            // Get current authenticated user from security context
            String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
            User user = userService.findByUsername(username).orElseThrow(() -> 
                new RuntimeException("User not found"));
            return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all users (Admin only)
     */
    @GetMapping
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.findById(id).orElseThrow(() -> 
                new RuntimeException("User not found"));
            return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get users by role (Admin only)
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        try {
            List<User> users = userService.getUsersByRole(User.UserRole.valueOf(role.toUpperCase()));
            return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Search users by name
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> searchUsers(@RequestParam String name) {
        List<User> users = userService.searchUsersByName(name);
        return ResponseEntity.ok(ApiResponse.success("Users found", users));
    }

    /**
     * Update user
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UserRegistrationRequest request) {
        try {
            User existingUser = userService.findById(id).orElseThrow(() -> 
                new RuntimeException("User not found"));
            
            existingUser.setUsername(request.getUsername());
            existingUser.setEmail(request.getEmail());
            existingUser.setFullName(request.getFullName());
            existingUser.setPhoneNumber(request.getPhoneNumber());
            existingUser.setRole(request.getRole());
            
            User updatedUser = userService.updateUser(existingUser);
            return ResponseEntity.ok(ApiResponse.success("User updated successfully", updatedUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Deactivate user (Admin only)
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        try {
            User user = userService.deactivateUser(id);
            return ResponseEntity.ok(ApiResponse.success("User deactivated successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Activate user (Admin only)
     */
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> activateUser(@PathVariable Long id) {
        try {
            User user = userService.activateUser(id);
            return ResponseEntity.ok(ApiResponse.success("User activated successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete user (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get user statistics (Admin only)
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<?> getUserStats() {
        long totalUsers = userService.getTotalUsers();
        long activeUsers = userService.getActiveUsersCount();
        long venueAdmins = userService.getUsersCountByRole(User.UserRole.VENUE_ADMIN);
        long endUsers = userService.getUsersCountByRole(User.UserRole.END_USER);

        return ResponseEntity.ok(ApiResponse.success("User statistics", 
            new UserStats(totalUsers, activeUsers, venueAdmins, endUsers)));
    }

    // Inner class for user statistics
    public static class UserStats {
        private long totalUsers;
        private long activeUsers;
        private long venueAdmins;
        private long endUsers;

        public UserStats(long totalUsers, long activeUsers, long venueAdmins, long endUsers) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
            this.venueAdmins = venueAdmins;
            this.endUsers = endUsers;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getActiveUsers() { return activeUsers; }
        public long getVenueAdmins() { return venueAdmins; }
        public long getEndUsers() { return endUsers; }
    }
}
