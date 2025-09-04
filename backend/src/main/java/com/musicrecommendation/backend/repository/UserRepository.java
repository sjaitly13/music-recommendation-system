package com.musicrecommendation.backend.repository;

import com.musicrecommendation.backend.entity.User;
import com.musicrecommendation.backend.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity.
 * 
 * Provides data access methods for:
 * - Basic CRUD operations
 * - User authentication queries
 * - User activity tracking
 * - Custom business logic queries
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username (case-insensitive)
     */
    Optional<User> findByUsernameIgnoreCase(String username);

    /**
     * Find user by email (case-insensitive)
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Check if username exists (case-insensitive)
     */
    boolean existsByUsernameIgnoreCase(String username);

    /**
     * Check if email exists (case-insensitive)
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Find active users
     */
    List<User> findByIsActiveTrue();

    /**
     * Find users by role
     */
    List<User> findByRole(UserRole role);

    /**
     * Find users created after a specific date
     */
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find users who logged in recently
     */
    List<User> findByLastLoginAfter(LocalDateTime date);

    /**
     * Find users with partial username match
     */
    List<User> findByUsernameContainingIgnoreCase(String username);

    /**
     * Find users with partial email match
     */
    List<User> findByEmailContainingIgnoreCase(String email);

    /**
     * Count active users
     */
    long countByIsActiveTrue();

    /**
     * Find users by multiple roles
     */
    @Query("SELECT u FROM User u WHERE u.role IN :roles")
    List<User> findByRoles(@Param("roles") List<UserRole> roles);

    /**
     * Find users who haven't logged in for a while
     */
    @Query("SELECT u FROM User u WHERE u.lastLogin < :date OR u.lastLogin IS NULL")
    List<User> findInactiveUsers(@Param("date") LocalDateTime date);

    /**
     * Find users with most recent activity
     */
    @Query("SELECT u FROM User u ORDER BY u.lastLogin DESC NULLS LAST")
    List<User> findUsersByRecentActivity();

    /**
     * Find users by registration date range
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findByRegistrationDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find users with profile pictures
     */
    @Query("SELECT u FROM User u WHERE u.profilePictureUrl IS NOT NULL AND u.profilePictureUrl != ''")
    List<User> findUsersWithProfilePictures();

    /**
     * Find users by first name or last name
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByFirstNameOrLastNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Count users by role
     */
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    /**
     * Find users with most ratings
     */
    @Query("SELECT u FROM User u JOIN u.ratings r GROUP BY u ORDER BY COUNT(r) DESC")
    List<User> findUsersByRatingCount();

    /**
     * Find users with most listening activity
     */
    @Query("SELECT u FROM User u JOIN u.listeningHistory lh GROUP BY u ORDER BY COUNT(lh) DESC")
    List<User> findUsersByListeningActivity();
}
