package com.bonplan.tunisie.repository;

import com.bonplan.tunisie.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email address
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find users by role
     */
    Page<User> findByRole(User.Role role, Pageable pageable);

    /**
     * Find users by enabled status
     */
    Page<User> findByEnabled(boolean enabled, Pageable pageable);

    /**
     * Find users created after a specific date
     */
    Page<User> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Search users by first name or last name (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find users by email pattern (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :emailPattern, '%'))")
    Page<User> findByEmailContainingIgnoreCase(@Param("emailPattern") String emailPattern, Pageable pageable);

    /**
     * Count users by role
     */
    long countByRole(User.Role role);

    /**
     * Count enabled users
     */
    long countByEnabled(boolean enabled);

    /**
     * Find recent users (registered in last N days)
     */
    @Query("SELECT u FROM User u WHERE u.createdAt >= :since")
    Page<User> findRecentUsers(@Param("since") LocalDateTime since, Pageable pageable);

    /**
     * Find users with bookings
     */
    @Query("SELECT DISTINCT u FROM User u WHERE u.bookings IS NOT EMPTY")
    Page<User> findUsersWithBookings(Pageable pageable);

    /**
     * Find users with reviews
     */
    @Query("SELECT DISTINCT u FROM User u WHERE u.reviews IS NOT EMPTY")
    Page<User> findUsersWithReviews(Pageable pageable);
}