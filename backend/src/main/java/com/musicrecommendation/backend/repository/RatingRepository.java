package com.musicrecommendation.backend.repository;

import com.musicrecommendation.backend.entity.Rating;
import com.musicrecommendation.backend.entity.Song;
import com.musicrecommendation.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Rating entity.
 * 
 * Provides data access methods for:
 * - Basic CRUD operations
 * - Rating analytics and statistics
 * - User rating history
 * - Song rating statistics
 */
@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    /**
     * Find rating by user and song
     */
    Optional<Rating> findByUserAndSong(User user, Song song);

    /**
     * Find all ratings by user
     */
    List<Rating> findByUser(User user);

    /**
     * Find all ratings by song
     */
    List<Rating> findBySong(Song song);

    /**
     * Find ratings by user with pagination
     */
    Page<Rating> findByUser(User user, Pageable pageable);

    /**
     * Find ratings by song with pagination
     */
    Page<Rating> findBySong(Song song, Pageable pageable);

    /**
     * Find ratings by rating value
     */
    List<Rating> findByRatingValue(Integer ratingValue);

    /**
     * Find positive ratings (4-5 stars)
     */
    List<Rating> findByRatingValueGreaterThanEqual(Integer minRating);

    /**
     * Find negative ratings (1-2 stars)
     */
    List<Rating> findByRatingValueLessThanEqual(Integer maxRating);

    /**
     * Find like ratings
     */
    List<Rating> findByIsLikeTrue();

    /**
     * Find dislike ratings
     */
    List<Rating> findByIsLikeFalse();

    /**
     * Find ratings created after a specific date
     */
    List<Rating> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find ratings created between dates
     */
    List<Rating> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find ratings by user and rating value
     */
    List<Rating> findByUserAndRatingValue(User user, Integer ratingValue);

    /**
     * Find ratings by song and rating value
     */
    List<Rating> findBySongAndRatingValue(Song song, Integer ratingValue);

    /**
     * Count ratings by user
     */
    long countByUser(User user);

    /**
     * Count ratings by song
     */
    long countBySong(Song song);

    /**
     * Count ratings by rating value
     */
    long countByRatingValue(Integer ratingValue);

    /**
     * Count positive ratings by user
     */
    long countByUserAndRatingValueGreaterThanEqual(User user, Integer minRating);

    /**
     * Count negative ratings by user
     */
    long countByUserAndRatingValueLessThanEqual(User user, Integer maxRating);

    /**
     * Find average rating for a song
     */
    @Query("SELECT AVG(r.ratingValue) FROM Rating r WHERE r.song = :song")
    Double findAverageRatingBySong(@Param("song") Song song);

    /**
     * Find average rating by user
     */
    @Query("SELECT AVG(r.ratingValue) FROM Rating r WHERE r.user = :user")
    Double findAverageRatingByUser(@Param("user") User user);

    /**
     * Find most recent ratings
     */
    @Query("SELECT r FROM Rating r ORDER BY r.createdAt DESC")
    Page<Rating> findRecentRatings(Pageable pageable);

    /**
     * Find ratings with comments
     */
    @Query("SELECT r FROM Rating r WHERE r.comment IS NOT NULL AND r.comment != ''")
    List<Rating> findRatingsWithComments();

    /**
     * Find ratings by user with comments
     */
    @Query("SELECT r FROM Rating r WHERE r.user = :user AND r.comment IS NOT NULL AND r.comment != ''")
    List<Rating> findUserRatingsWithComments(@Param("user") User user);

    /**
     * Find ratings by song with comments
     */
    @Query("SELECT r FROM Rating r WHERE r.song = :song AND r.comment IS NOT NULL AND r.comment != ''")
    List<Rating> findSongRatingsWithComments(@Param("song") Song song);

    /**
     * Find top rated songs
     */
    @Query("SELECT r.song, AVG(r.ratingValue) as avgRating FROM Rating r GROUP BY r.song ORDER BY avgRating DESC")
    Page<Object[]> findTopRatedSongs(Pageable pageable);

    /**
     * Find most active raters
     */
    @Query("SELECT r.user, COUNT(r) as ratingCount FROM Rating r GROUP BY r.user ORDER BY ratingCount DESC")
    Page<Object[]> findMostActiveRaters(Pageable pageable);

    /**
     * Find rating distribution for a song
     */
    @Query("SELECT r.ratingValue, COUNT(r) FROM Rating r WHERE r.song = :song GROUP BY r.ratingValue ORDER BY r.ratingValue")
    List<Object[]> findRatingDistributionBySong(@Param("song") Song song);

    /**
     * Find rating distribution for a user
     */
    @Query("SELECT r.ratingValue, COUNT(r) FROM Rating r WHERE r.user = :user GROUP BY r.ratingValue ORDER BY r.ratingValue")
    List<Object[]> findRatingDistributionByUser(@Param("user") User user);

    /**
     * Find similar users based on rating patterns
     */
    @Query("SELECT r2.user FROM Rating r1 JOIN Rating r2 ON r1.song = r2.song " +
           "WHERE r1.user = :user AND r2.user != :user " +
           "AND ABS(r1.ratingValue - r2.ratingValue) <= 1 " +
           "GROUP BY r2.user ORDER BY COUNT(r2) DESC")
    List<User> findSimilarUsers(@Param("user") User user);

    /**
     * Find songs rated similarly by user
     */
    @Query("SELECT r2.song FROM Rating r1 JOIN Rating r2 ON r1.user = r2.user " +
           "WHERE r1.song = :song AND r2.song != :song " +
           "AND ABS(r1.ratingValue - r2.ratingValue) <= 1 " +
           "GROUP BY r2.song ORDER BY COUNT(r2) DESC")
    List<Song> findSimilarRatedSongs(@Param("song") Song song);

    /**
     * Find ratings by date range for analytics
     */
    @Query("SELECT DATE(r.createdAt), COUNT(r), AVG(r.ratingValue) " +
           "FROM Rating r WHERE r.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(r.createdAt) ORDER BY DATE(r.createdAt)")
    List<Object[]> findRatingAnalyticsByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find ratings by genre
     */
    @Query("SELECT r FROM Rating r JOIN r.song s WHERE LOWER(s.genre) = LOWER(:genre)")
    List<Rating> findRatingsByGenre(@Param("genre") String genre);

    /**
     * Find average rating by genre
     */
    @Query("SELECT s.genre, AVG(r.ratingValue) FROM Rating r JOIN r.song s " +
           "WHERE s.genre IS NOT NULL GROUP BY s.genre ORDER BY AVG(r.ratingValue) DESC")
    List<Object[]> findAverageRatingByGenre();

    /**
     * Find ratings that need moderation (negative ratings with comments)
     */
    @Query("SELECT r FROM Rating r WHERE r.ratingValue <= 2 AND r.comment IS NOT NULL AND r.comment != ''")
    List<Rating> findRatingsNeedingModeration();
}
