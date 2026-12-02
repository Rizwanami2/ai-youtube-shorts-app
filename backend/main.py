import asyncio
from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from gemini_video import GeminiVideoGenerator

load_dotenv()

app = FastAPI(title="AI Shorts Backend", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

video_gen = GeminiVideoGenerator()


class VideoRequest(BaseModel):
    topic: str = Field(..., min_length=1, max_length=500)
    language: str = Field(default="en", min_length=2, max_length=16)


class ImageToVideoRequest(BaseModel):
    image_base64: str = Field(..., min_length=1)
    prompt: str = Field(..., min_length=1, max_length=500)
    mime_type: str = Field(default="image/jpeg")


@app.get("/")
async def root():
    return {
        "message": "AI Shorts Backend is running",
        "gemini": "ready" if video_gen.is_configured() else "missing_api_key",
        "model": video_gen.model,
    }


@app.post("/generate")
async def generate_video(request: VideoRequest):
    topic = request.topic.strip()
    if not topic:
        raise HTTPException(status_code=400, detail="Topic must not be empty.")

    result = await asyncio.to_thread(
        video_gen.generate_from_topic,
        topic,
        request.language.strip() or "en",
    )
    if result["status"] == "error":
        raise HTTPException(status_code=500, detail=result["message"])
    return result


@app.post("/generate-from-image")
async def generate_from_image(request: ImageToVideoRequest):
    prompt = request.prompt.strip()
    if not prompt:
        raise HTTPException(status_code=400, detail="Prompt must not be empty.")

    result = await asyncio.to_thread(
        video_gen.generate_from_image,
        request.image_base64,
        prompt,
        request.mime_type,
    )
    if result["status"] == "error":
        raise HTTPException(status_code=500, detail=result["message"])
    return result
