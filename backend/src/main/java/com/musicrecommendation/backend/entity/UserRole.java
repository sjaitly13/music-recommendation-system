package com.musicrecommendation.backend.entity;

/**
 * Enum representing user roles in the music recommendation system.
 * 
 * This enum defines the different roles that users can have:
 * - USER: Regular user with basic permissions
 * - ADMIN: Administrator with full system access
 * - MODERATOR: Moderator with content management permissions
 */
public enum UserRole {
    USER,
    ADMIN,
    MODERATOR
}
