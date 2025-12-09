from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
import uvicorn
from database import init_db
from routers import notifications
import os

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup
    print("✓ Initializing database...")
    init_db()
    print("✓ Database initialized")
    yield
    # Shutdown
    print("✓ Shutting down...")

app = FastAPI(
    title="Notification Service",
    description="Notification Service for EarthSafe SOA",
    version="1.0.0",
    lifespan=lifespan
)

# CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Routes
app.include_router(notifications.router, prefix="/api/notifications", tags=["notifications"])

@app.get("/health")
async def health_check():
    return {
        "status": "UP",
        "service": "notification-service",
        "timestamp": __import__("datetime").datetime.now().isoformat()
    }

if __name__ == "__main__":
    port = int(os.getenv("PORT", "8084"))
    uvicorn.run("main:app", host="0.0.0.0", port=port, reload=True)
