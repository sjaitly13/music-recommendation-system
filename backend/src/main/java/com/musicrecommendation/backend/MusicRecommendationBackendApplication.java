package com.musicrecommendation.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main Spring Boot application class for the Music Recommendation System.
 * 
 * This application provides:
 * - RESTful APIs for user management and music recommendations
 * - JWT-based authentication and authorization
 * - Integration with PostgreSQL database
 * - Caching for improved performance
 * - Integration with Python ML service
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
public class MusicRecommendationBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MusicRecommendationBackendApplication.class, args);
    }
}
