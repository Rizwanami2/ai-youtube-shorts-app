from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from gemini_video import GeminiVideoGenerator
import os
from dotenv import load_dotenv

load_dotenv()

app = FastAPI(title="AI Shorts Backend")
video_gen = GeminiVideoGenerator()

class VideoRequest(BaseModel):
    topic: str
    language: str = "en"

class ImageToVideoRequest(BaseModel):
    image_base64: str
    prompt: str

@app.post("/generate")
async def generate_video(request: VideoRequest):
    result = video_gen.generate_from_topic(request.topic, request.language)
    if result["status"] == "error":
        raise HTTPException(status_code=500, detail=result["message"])
    return result

@app.post("/generate-from-image")
async def generate_from_image(request: ImageToVideoRequest):
    result = video_gen.generate_from_image(request.image_base64, request.prompt)
    if result["status"] == "error":
        raise HTTPException(status_code=500, detail=result["message"])
    return result

@app.get("/")
async def root():
    return {"message": "AI Shorts Backend is running", "gemini": "ready"}
