from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="AI Shorts Backend")

class VideoRequest(BaseModel):
    topic: str
    language: str = "en"

@app.post("/generate")
async def generate_video(request: VideoRequest):
    # TODO: Integrate Gemini Omni for image-to-video
    return {
        "status": "processing",
        "topic": request.topic,
        "message": "Video generation will use Gemini Omni 1.2 Flash"
    }

@app.get("/")
async def root():
    return {"message": "AI Shorts Backend is running"}
