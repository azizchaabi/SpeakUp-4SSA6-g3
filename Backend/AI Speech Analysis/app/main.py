"""
SpeakUP - AI Speech Analysis Microservice
Entrypoint and FastAPI application configuration with Eureka Client registration.
"""

import logging
import os
import sys
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import RedirectResponse
import py_eureka_client.eureka_client as eureka_client

from app.messaging.rabbitmq_publisher import rabbitmq_publisher
from app.routers.speech_router import router as speech_router

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("ai_speech_analysis")


def get_service_port() -> int:
    """
    Resolve the microservice port from command line arguments (--port),
    the PORT environment variable, or fallback to default 8000.
    """
    if "--port" in sys.argv:
        try:
            port_index = sys.argv.index("--port") + 1
            if port_index < len(sys.argv):
                return int(sys.argv[port_index])
        except (ValueError, IndexError):
            pass

    try:
        return int(os.getenv("PORT", 8000))
    except ValueError:
        return 8000


def get_service_host() -> str:
    """
    Resolve the microservice host announced to Eureka.
    Falls back to INSTANCE_HOST, HOST, or 'localhost'.
    """
    if "--host" in sys.argv:
        try:
            host_index = sys.argv.index("--host") + 1
            if host_index < len(sys.argv):
                host_val = sys.argv[host_index]
                if host_val not in ("0.0.0.0", "::"):
                    return host_val
        except (ValueError, IndexError):
            pass

    return os.getenv("INSTANCE_HOST", os.getenv("HOST", "localhost"))


@asynccontextmanager
async def lifespan(app: FastAPI):
    """
    FastAPI lifespan context manager handling Eureka client lifecycle:
    - Automatically registers the microservice instance on startup.
    - Gracefully deregisters and stops the Eureka client on shutdown.
    """
    eureka_server = os.getenv("EUREKA_SERVER", "http://localhost:8761/eureka")
    app_name = os.getenv("EUREKA_APP_NAME", "AI-SPEECH-ANALYSIS")
    instance_port = get_service_port()
    instance_host = get_service_host()
    # Differentiate instances in Eureka dashboard (e.g., AI-SPEECH-ANALYSIS:localhost:8000)
    instance_id = os.getenv("INSTANCE_ID", f"{app_name}:{instance_host}:{instance_port}")

    eureka_registered = False
    logger.info(
        f"[Eureka] Registering instance '{instance_id}' for service '{app_name}' "
        f"at http://{instance_host}:{instance_port} with Eureka server: {eureka_server}"
    )

    try:
        await eureka_client.init_async(
            eureka_server=eureka_server,
            app_name=app_name,
            instance_port=instance_port,
            instance_host=instance_host,
            instance_id=instance_id,
            home_page_url=f"http://{instance_host}:{instance_port}/",
            status_page_url=f"http://{instance_host}:{instance_port}/api/speech/status",
            health_check_url=f"http://{instance_host}:{instance_port}/health",
        )
        eureka_registered = True
        logger.info(f"[Eureka] Successfully registered '{app_name}' with Eureka server.")
    except Exception as exc:
        logger.warning(
            f"[Eureka] Failed to connect to Eureka server at {eureka_server}: {exc}. "
            "Microservice will continue running in standalone mode."
        )

    await rabbitmq_publisher.connect()

    yield

    # Shutdown phase
    await rabbitmq_publisher.close()
    if eureka_registered:
        logger.info(f"[Eureka] Deregistering '{instance_id}' from Eureka server...")
        try:
            await eureka_client.stop_async()
            logger.info("[Eureka] Eureka client stopped and deregistered successfully.")
        except Exception as exc:
            logger.warning(f"[Eureka] Error while stopping Eureka client: {exc}")
    else:
        logger.info("[Eureka] Eureka client was not registered; shutting down cleanly.")


app = FastAPI(
    title="SpeakUP - AI Speech Analysis",
    description="Microservice responsible for AI-based oral speech analysis.",
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc",
    openapi_url="/openapi.json",
    lifespan=lifespan,
)

# Enable CORS for frontend and service integration
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include speech analysis router
app.include_router(speech_router)


@app.get("/", include_in_schema=False)
async def root_redirect():
    """Redirect root requests to interactive Swagger UI documentation."""
    return RedirectResponse(url="/docs")


@app.get("/health", tags=["Health"], summary="Health check endpoint for Eureka and orchestrators")
async def health_check():
    """Return health status UP for Eureka health checks."""
    return {"status": "UP"}


@app.get("/info", tags=["Health"], summary="Metadata information endpoint for Eureka")
async def info_check():
    """Return service identification and status for Eureka status page."""
    return {
        "service": "AI-SPEECH-ANALYSIS",
        "status": "UP",
        "version": "1.0.0"
    }


if __name__ == "__main__":
    import uvicorn

    port = get_service_port()
    host = os.getenv("HOST", "127.0.0.1")
    logger.info(f"Starting server on {host}:{port} ...")
    uvicorn.run("app.main:app", host=host, port=port, reload=True)
