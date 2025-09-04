package com.musicrecommendation.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Rating entity representing a user's rating of a song.
 * 
 * This entity stores:
 * - User's rating (1-5 stars or like/dislike)
 * - Timestamps for when the rating was given
 * - Relationships with User and Song entities
 */
@Entity
@Table(name = "ratings", indexes = {
    @Index(name = "idx_rating_user_song", columnList = "user_id,song_id"),
    @Index(name = "idx_rating_value", columnList = "rating_value"),
    @Index(name = "idx_rating_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Song is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;

    @NotNull(message = "Rating value is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "rating_value", nullable = false)
    private Integer ratingValue;

    @Column(name = "is_like")
    private Boolean isLike;

    @Column(name = "comment", length = 500)
    private String comment;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Rating() {}

    public Rating(User user, Song song, Integer ratingValue) {
        this.user = user;
        this.song = song;
        this.ratingValue = ratingValue;
    }

    public Rating(User user, Song song, Boolean isLike) {
        this.user = user;
        this.song = song;
        this.isLike = isLike;
        this.ratingValue = isLike ? 5 : 1; // Convert like/dislike to 1-5 scale
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        this.song = song;
    }

    public Integer getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(Integer ratingValue) {
        this.ratingValue = ratingValue;
    }

    public Boolean getIsLike() {
        return isLike;
    }

    public void setIsLike(Boolean isLike) {
        this.isLike = isLike;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods
    public boolean isPositiveRating() {
        return ratingValue != null && ratingValue >= 4;
    }

    public boolean isNegativeRating() {
        return ratingValue != null && ratingValue <= 2;
    }

    public String getRatingDescription() {
        if (ratingValue == null) return "No rating";
        switch (ratingValue) {
            case 1: return "Dislike";
            case 2: return "Poor";
            case 3: return "Average";
            case 4: return "Good";
            case 5: return "Excellent";
            default: return "Unknown";
        }
    }

    @Override
    public String toString() {
        return "Rating{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", songId=" + (song != null ? song.getId() : null) +
                ", ratingValue=" + ratingValue +
                ", isLike=" + isLike +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rating rating = (Rating) o;
        return id != null && id.equals(rating.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
