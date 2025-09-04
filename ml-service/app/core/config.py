"""
Configuration settings for the Music Recommendation ML Service.
"""

import os
from typing import List
from pydantic import BaseSettings

class Settings(BaseSettings):
    """Application settings"""
    
    # Server Configuration
    HOST: str = "0.0.0.0"
    PORT: int = 5000
    DEBUG: bool = False
    
    # Database Configuration
    DATABASE_URL: str = "postgresql://postgres:password@localhost:5432/music_recommendation"
    
    # CORS Configuration
    ALLOWED_ORIGINS: List[str] = [
        "http://localhost:3000",
        "http://127.0.0.1:3000",
        "http://localhost:8080",
        "http://127.0.0.1:8080"
    ]
    
    # ML Model Configuration
    MODEL_DIR: str = "models"
    COLLABORATIVE_MODEL_PATH: str = "models/collaborative_filtering.pkl"
    CONTENT_BASED_MODEL_PATH: str = "models/content_based_filtering.pkl"
    HYBRID_MODEL_PATH: str = "models/hybrid_recommendation.pkl"
    
    # Recommendation Configuration
    DEFAULT_RECOMMENDATION_LIMIT: int = 10
    MAX_RECOMMENDATION_LIMIT: int = 50
    MIN_RATINGS_FOR_COLLABORATIVE: int = 5
    SIMILARITY_THRESHOLD: float = 0.3
    
    # Cache Configuration
    REDIS_URL: str = "redis://localhost:6379"
    CACHE_TTL: int = 3600  # 1 hour
    
    # Logging Configuration
    LOG_LEVEL: str = "INFO"
    LOG_FORMAT: str = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"
    
    # Model Training Configuration
    TRAINING_DATA_SIZE: float = 0.8
    TEST_DATA_SIZE: float = 0.2
    RANDOM_STATE: int = 42
    
    # Collaborative Filtering Configuration
    COLLABORATIVE_ALGORITHM: str = "cosine"  # cosine, pearson, euclidean
    MIN_SIMILARITY: float = 0.1
    MAX_NEIGHBORS: int = 50
    
    # Content-Based Filtering Configuration
    CONTENT_FEATURES: List[str] = [
        "danceability", "energy", "valence", "tempo",
        "acousticness", "instrumentalness", "liveness", "speechiness"
    ]
    FEATURE_WEIGHTS: dict = {
        "danceability": 1.0,
        "energy": 1.0,
        "valence": 1.0,
        "tempo": 0.5,
        "acousticness": 0.8,
        "instrumentalness": 0.8,
        "liveness": 0.6,
        "speechiness": 0.4
    }
    
    # Hybrid Configuration
    DEFAULT_COLLABORATIVE_WEIGHT: float = 0.6
    DEFAULT_CONTENT_WEIGHT: float = 0.4
    
    # API Configuration
    API_PREFIX: str = "/api/v1"
    API_TITLE: str = "Music Recommendation ML Service"
    API_VERSION: str = "1.0.0"
    
    # Security Configuration
    SECRET_KEY: str = "your-super-secret-key-for-ml-service"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 30
    
    # Monitoring Configuration
    ENABLE_METRICS: bool = True
    METRICS_PORT: int = 9090
    
    # Background Task Configuration
    MAX_WORKERS: int = 4
    TASK_TIMEOUT: int = 300  # 5 minutes
    
    class Config:
        env_file = ".env"
        case_sensitive = True

# Create settings instance
settings = Settings()

# Ensure model directory exists
os.makedirs(settings.MODEL_DIR, exist_ok=True)
