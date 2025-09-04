"""
Music Recommendation ML Service

This FastAPI application provides machine learning services for the music recommendation system.
It includes collaborative filtering, content-based filtering, and hybrid recommendation algorithms.

Features:
- Collaborative filtering using user-item matrix
- Content-based filtering using audio features
- Hybrid recommendations combining both approaches
- Model training and evaluation endpoints
- Real-time prediction services
"""

import os
import logging
from typing import List, Dict, Any, Optional
from datetime import datetime

from fastapi import FastAPI, HTTPException, Depends, BackgroundTasks
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import uvicorn

from app.core.config import settings
from app.core.database import get_database
from app.models.recommendation import (
    RecommendationRequest,
    RecommendationResponse,
    UserPreferences,
    SongFeatures
)
from app.services.recommendation_service import RecommendationService
from app.services.model_service import ModelService
from app.services.data_service import DataService

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Create FastAPI app
app = FastAPI(
    title="Music Recommendation ML Service",
    description="Machine learning service for music recommendations",
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc"
)

# Add CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.ALLOWED_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Initialize services
recommendation_service = RecommendationService()
model_service = ModelService()
data_service = DataService()

@app.on_event("startup")
async def startup_event():
    """Initialize services on startup"""
    logger.info("Starting Music Recommendation ML Service...")
    
    try:
        # Initialize database connection
        await get_database()
        logger.info("Database connection established")
        
        # Load pre-trained models
        await model_service.load_models()
        logger.info("Models loaded successfully")
        
        # Initialize recommendation service
        await recommendation_service.initialize()
        logger.info("Recommendation service initialized")
        
    except Exception as e:
        logger.error(f"Error during startup: {e}")
        raise

@app.on_event("shutdown")
async def shutdown_event():
    """Cleanup on shutdown"""
    logger.info("Shutting down Music Recommendation ML Service...")

@app.get("/")
async def root():
    """Health check endpoint"""
    return {
        "message": "Music Recommendation ML Service",
        "version": "1.0.0",
        "status": "running",
        "timestamp": datetime.utcnow().isoformat()
    }

@app.get("/health")
async def health_check():
    """Detailed health check"""
    try:
        # Check database connection
        db_status = await data_service.check_database_connection()
        
        # Check model status
        model_status = model_service.get_model_status()
        
        return {
            "status": "healthy",
            "database": db_status,
            "models": model_status,
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Health check failed: {e}")
        raise HTTPException(status_code=503, detail="Service unhealthy")

@app.post("/recommendations", response_model=RecommendationResponse)
async def get_recommendations(
    request: RecommendationRequest,
    background_tasks: BackgroundTasks
):
    """
    Get personalized music recommendations for a user.
    
    This endpoint provides:
    - Collaborative filtering recommendations
    - Content-based filtering recommendations
    - Hybrid recommendations combining both approaches
    """
    try:
        logger.info(f"Generating recommendations for user {request.user_id}")
        
        # Get recommendations
        recommendations = await recommendation_service.get_recommendations(
            user_id=request.user_id,
            limit=request.limit,
            algorithm=request.algorithm,
            include_metadata=request.include_metadata
        )
        
        # Log recommendation request in background
        background_tasks.add_task(
            data_service.log_recommendation_request,
            user_id=request.user_id,
            algorithm=request.algorithm,
            count=len(recommendations)
        )
        
        return RecommendationResponse(
            user_id=request.user_id,
            recommendations=recommendations,
            algorithm=request.algorithm,
            timestamp=datetime.utcnow().isoformat()
        )
        
    except Exception as e:
        logger.error(f"Error generating recommendations: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/recommendations/collaborative")
async def get_collaborative_recommendations(
    user_id: int,
    limit: int = 10
):
    """Get collaborative filtering recommendations"""
    try:
        recommendations = await recommendation_service.get_collaborative_recommendations(
            user_id=user_id,
            limit=limit
        )
        return {
            "user_id": user_id,
            "recommendations": recommendations,
            "algorithm": "collaborative",
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Error in collaborative recommendations: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/recommendations/content-based")
async def get_content_based_recommendations(
    user_id: int,
    limit: int = 10
):
    """Get content-based filtering recommendations"""
    try:
        recommendations = await recommendation_service.get_content_based_recommendations(
            user_id=user_id,
            limit=limit
        )
        return {
            "user_id": user_id,
            "recommendations": recommendations,
            "algorithm": "content-based",
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Error in content-based recommendations: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/recommendations/hybrid")
async def get_hybrid_recommendations(
    user_id: int,
    limit: int = 10,
    collaborative_weight: float = 0.6,
    content_weight: float = 0.4
):
    """Get hybrid recommendations combining collaborative and content-based filtering"""
    try:
        recommendations = await recommendation_service.get_hybrid_recommendations(
            user_id=user_id,
            limit=limit,
            collaborative_weight=collaborative_weight,
            content_weight=content_weight
        )
        return {
            "user_id": user_id,
            "recommendations": recommendations,
            "algorithm": "hybrid",
            "weights": {
                "collaborative": collaborative_weight,
                "content": content_weight
            },
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Error in hybrid recommendations: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/models/status")
async def get_model_status():
    """Get status of all ML models"""
    try:
        status = model_service.get_model_status()
        return status
    except Exception as e:
        logger.error(f"Error getting model status: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/models/train")
async def train_models(background_tasks: BackgroundTasks):
    """Train or retrain all recommendation models"""
    try:
        # Start training in background
        background_tasks.add_task(model_service.train_all_models)
        
        return {
            "message": "Model training started",
            "status": "training",
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Error starting model training: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/models/evaluate")
async def evaluate_models():
    """Evaluate model performance"""
    try:
        metrics = await model_service.evaluate_models()
        return {
            "metrics": metrics,
            "timestamp": datetime.utcnow().isoformat()
        }
    except Exception as e:
        logger.error(f"Error evaluating models: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/analytics/user/{user_id}")
async def get_user_analytics(user_id: int):
    """Get analytics for a specific user"""
    try:
        analytics = await data_service.get_user_analytics(user_id)
        return analytics
    except Exception as e:
        logger.error(f"Error getting user analytics: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/analytics/song/{song_id}")
async def get_song_analytics(song_id: int):
    """Get analytics for a specific song"""
    try:
        analytics = await data_service.get_song_analytics(song_id)
        return analytics
    except Exception as e:
        logger.error(f"Error getting song analytics: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.exception_handler(Exception)
async def global_exception_handler(request, exc):
    """Global exception handler"""
    logger.error(f"Unhandled exception: {exc}")
    return JSONResponse(
        status_code=500,
        content={
            "error": "Internal server error",
            "message": str(exc),
            "timestamp": datetime.utcnow().isoformat()
        }
    )

if __name__ == "__main__":
    uvicorn.run(
        "main:app",
        host=settings.HOST,
        port=settings.PORT,
        reload=settings.DEBUG,
        log_level="info"
    )
