package com.musicrecommendation.backend.entity;

/**
 * Enum representing the visibility of a playlist.
 * 
 * This enum defines the different visibility levels:
 * - PRIVATE: Only the owner can see and modify
 * - PUBLIC: Anyone can see, only owner can modify
 * - COLLABORATIVE: Owner and collaborators can modify
 */
public enum PlaylistVisibility {
    PRIVATE,
    PUBLIC,
    COLLABORATIVE
}
