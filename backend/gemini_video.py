import os
import base64
from google import genai
from google.genai import types

class GeminiVideoGenerator:
    def __init__(self):
        self.client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))
        self.model = "gemini-omni-1.2-flash"

    def generate_from_topic(self, topic: str, language: str = "en") -> dict:
        """Generate a short video from a text topic using Gemini Omni."""
        prompt = f"""
        Create a 8-12 second engaging YouTube Shorts style video about: {topic}.
        Language: {language}.
        Make it dynamic, with clear visuals and natural motion.
        Include subtle background music style audio.
        """

        try:
            interaction = self.client.interactions.create(
                model=self.model,
                input=[{"type": "text", "text": prompt}],
                generation_config=types.GenerationConfig(
                    video_config=types.VideoConfig(
                        duration="10",
                        aspect_ratio="9:16",
                        resolution="720p"
                    )
                )
            )

            video_data = interaction.output_video.data if hasattr(interaction, 'output_video') else None
            return {
                "status": "success",
                "topic": topic,
                "video_base64": video_data,
                "message": "Video generated with Gemini Omni"
            }
        except Exception as e:
            return {"status": "error", "message": str(e)}

    def generate_from_image(self, image_base64: str, prompt: str) -> dict:
        """Image-to-video generation."""
        try:
            interaction = self.client.interactions.create(
                model=self.model,
                input=[
                    {"type": "image", "data": image_base64, "mime_type": "image/jpeg"},
                    {"type": "text", "text": prompt}
                ],
                generation_config=types.GenerationConfig(
                    video_config=types.VideoConfig(
                        task="image_to_video",
                        duration="8",
                        aspect_ratio="9:16"
                    )
                )
            )
            return {"status": "success", "video_base64": interaction.output_video.data}
        except Exception as e:
            return {"status": "error", "message": str(e)}
