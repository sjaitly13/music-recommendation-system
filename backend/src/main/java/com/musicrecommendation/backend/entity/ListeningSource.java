package com.musicrecommendation.backend.entity;

/**
 * Enum representing the source of listening activity.
 * 
 * This enum tracks where users are listening to music:
 * - APP: Through the main application
 * - WEB: Through web browser
 * - MOBILE: Through mobile app
 * - EXTERNAL: Through external services (Spotify, YouTube, etc.)
 */
public enum ListeningSource {
    APP,
    WEB,
    MOBILE,
    EXTERNAL
}
