import base64
import os
from typing import Optional
from google import genai


class GeminiVideoGenerator:
    """Wrapper around Google Gemini Omni Interactions API for video generation."""

    def __init__(self) -> None:
        self.model = os.getenv("GEMINI_MODEL", "gemini-omni-1.2-flash")
        self._api_key = os.getenv("GEMINI_API_KEY", "").strip()
        self._client: Optional[genai.Client] = None

    def is_configured(self) -> bool:
        api_key = os.getenv("GEMINI_API_KEY", self._api_key).strip()
        return bool(api_key)

    def _get_client(self) -> genai.Client:
        api_key = os.getenv("GEMINI_API_KEY", self._api_key).strip()
        if not api_key:
            raise RuntimeError(
                "GEMINI_API_KEY is not set. Add it to backend/.env or environment variables."
            )
        if self._client is None or api_key != self._api_key:
            self._api_key = api_key
            self._client = genai.Client(api_key=api_key)
        return self._client

    @staticmethod
    def _extract_video_base64(interaction: object) -> Optional[str]:
        output_video = getattr(interaction, "output_video", None)
        if output_video is not None:
            data = getattr(output_video, "data", None)
            if isinstance(data, bytes):
                return base64.b64encode(data).decode("ascii")
            if isinstance(data, str) and data.strip():
                return data.strip()

        outputs = getattr(interaction, "outputs", None)
        if isinstance(outputs, list):
            for item in outputs:
                item_type = getattr(item, "type", "")
                if item_type == "video" or hasattr(item, "data"):
                    data = getattr(item, "data", None)
                    if isinstance(data, bytes):
                        return base64.b64encode(data).decode("ascii")
                    if isinstance(data, str) and data.strip():
                        return data.strip()
        return None

    def generate_from_topic(self, topic: str, language: str = "en") -> dict:
        """Generate a vertical 9:16 short video from a text topic using Gemini Omni."""
        prompt = (
            f"Create an engaging 10-second vertical YouTube Shorts video about: {topic}. "
            f"Spoken/text language: {language}. "
            "Use dynamic framing, crisp visuals, natural motion, and fitting background audio."
        )

        try:
            client = self._get_client()
            interaction = client.interactions.create(
                model=self.model,
                input=prompt,
                response_format={
                    "type": "video",
                    "aspect_ratio": "9:16",
                    "duration": "10s",
                    "resolution": "720p",
                },
            )

            video_data = self._extract_video_base64(interaction)
            if not video_data:
                return {
                    "status": "error",
                    "message": "Gemini Omni completed the interaction but did not return video data.",
                }

            return {
                "status": "success",
                "topic": topic,
                "video_base64": video_data,
                "mime_type": "video/mp4",
                "message": "Video generated with Gemini Omni",
            }
        except Exception as exc:
            return {"status": "error", "message": str(exc)}

    def generate_from_image(
        self,
        image_base64: str,
        prompt: str,
        mime_type: str = "image/jpeg",
    ) -> dict:
        """Generate a vertical 9:16 short video from a reference image and motion prompt."""
        clean_b64 = image_base64.split("base64,", 1)[-1].strip()
        if not clean_b64:
            return {"status": "error", "message": "image_base64 must not be empty."}

        try:
            client = self._get_client()
            interaction = client.interactions.create(
                model=self.model,
                input=[
                    {"type": "image", "data": clean_b64, "mime_type": mime_type},
                    {"type": "text", "text": prompt},
                ],
                response_format={
                    "type": "video",
                    "aspect_ratio": "9:16",
                    "duration": "8s",
                    "resolution": "720p",
                },
            )

            video_data = self._extract_video_base64(interaction)
            if not video_data:
                return {
                    "status": "error",
                    "message": "Gemini Omni completed the interaction but did not return video data.",
                }

            return {
                "status": "success",
                "video_base64": video_data,
                "mime_type": "video/mp4",
                "message": "Image-to-video generated with Gemini Omni",
            }
        except Exception as exc:
            return {"status": "error", "message": str(exc)}
