package com.musicrecommendation.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * ListeningHistory entity representing a user's listening activity.
 * 
 * This entity tracks:
 * - When a user listened to a song
 * - How long they listened (if available)
 * - Play count increments
 * - Listening session information
 */
@Entity
@Table(name = "listening_history", indexes = {
    @Index(name = "idx_listening_user_song", columnList = "user_id,song_id"),
    @Index(name = "idx_listening_created_at", columnList = "created_at"),
    @Index(name = "idx_listening_session", columnList = "session_id")
})
@EntityListeners(AuditingEntityListener.class)
public class ListeningHistory {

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

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "listen_duration_seconds")
    private Integer listenDurationSeconds;

    @Column(name = "play_count_increment")
    private Integer playCountIncrement = 1;

    @Column(name = "listening_source")
    @Enumerated(EnumType.STRING)
    private ListeningSource listeningSource = ListeningSource.APP;

    @Column(name = "device_info")
    private String deviceInfo;

    @Column(name = "ip_address")
    private String ipAddress;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public ListeningHistory() {}

    public ListeningHistory(User user, Song song) {
        this.user = user;
        this.song = song;
    }

    public ListeningHistory(User user, Song song, String sessionId) {
        this.user = user;
        this.song = song;
        this.sessionId = sessionId;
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

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getListenDurationSeconds() {
        return listenDurationSeconds;
    }

    public void setListenDurationSeconds(Integer listenDurationSeconds) {
        this.listenDurationSeconds = listenDurationSeconds;
    }

    public Integer getPlayCountIncrement() {
        return playCountIncrement;
    }

    public void setPlayCountIncrement(Integer playCountIncrement) {
        this.playCountIncrement = playCountIncrement;
    }

    public ListeningSource getListeningSource() {
        return listeningSource;
    }

    public void setListeningSource(ListeningSource listeningSource) {
        this.listeningSource = listeningSource;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public boolean isCompleteListen() {
        return listenDurationSeconds != null && 
               song.getDurationSeconds() != null &&
               listenDurationSeconds >= song.getDurationSeconds() * 0.7; // 70% of song duration
    }

    public String getFormattedListenDuration() {
        if (listenDurationSeconds == null) return "Unknown";
        int minutes = listenDurationSeconds / 60;
        int seconds = listenDurationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return "ListeningHistory{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", songId=" + (song != null ? song.getId() : null) +
                ", sessionId='" + sessionId + '\'' +
                ", listenDurationSeconds=" + listenDurationSeconds +
                ", listeningSource=" + listeningSource +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ListeningHistory that = (ListeningHistory) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
