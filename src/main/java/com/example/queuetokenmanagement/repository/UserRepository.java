package com.example.queuetokenmanagement.repository;

import com.example.queuetokenmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * User Repository - Provides database operations for User entity
 * 
 * This repository extends JpaRepository which provides basic CRUD operations.
 * We also define custom query methods for specific business requirements.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Find users by role
     */
    List<User> findByRole(User.UserRole role);
    
    /**
     * Find active users by role
     */
    List<User> findByRoleAndIsActiveTrue(User.UserRole role);
    
    /**
     * Find all active users
     */
    List<User> findByIsActiveTrue();
    
    /**
     * Find venue admins
     */
    @Query("SELECT u FROM User u WHERE u.role = 'VENUE_ADMIN' AND u.isActive = true")
    List<User> findActiveVenueAdmins();
    
    /**
     * Find users by role with pagination
     */
    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.createdAt DESC")
    List<User> findByRoleOrderByCreatedAtDesc(@Param("role") User.UserRole role);
    
    /**
     * Search users by name (partial match)
     */
    @Query("SELECT u FROM User u WHERE u.fullName LIKE %:name% OR u.username LIKE %:name%")
    List<User> searchUsersByName(@Param("name") String name);
    
    /**
     * Count users by role
     */
    long countByRole(User.UserRole role);
    
    /**
     * Count active users by role
     */
    long countByRoleAndIsActiveTrue(User.UserRole role);
}
