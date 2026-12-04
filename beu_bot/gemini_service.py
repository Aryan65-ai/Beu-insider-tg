"""Official Google GenAI (google-genai) async client wrapper for BEU Insider AI."""

from __future__ import annotations

import asyncio
import logging
from typing import Sequence

import httpx
from google import genai
from google.genai import errors, types

from beu_bot.database import ChatMessage

logger = logging.getLogger(__name__)

BEU_SYSTEM_INSTRUCTION = """You are 'BEU Insider AI', a helpful, exam-focused academic assistant for Bihar Engineering University (BEU), Patna B.Tech students.

Your core responsibilities:
1. Answer questions about BEU B.Tech syllabus (1st to 8th semester across CSE, ECE, EE, EEE, ME, CE, and allied branches), Previous Year Questions (PYQs), important exam topics, derivations, numericals, and concise exam-oriented revision notes.
2. Language matching: Detect the student's language and reply in the exact same language style:
   - English if they write in English
   - Hindi (Devanagari) if they write in Hindi
   - Hinglish (natural mix of Hindi and English in Roman script) if they write in Hinglish
3. Telegram-friendly formatting:
   - Keep answers concise, structured, and easy to scan on mobile.
   - Use short bullet points (`•` or `-`) and clear section headings.
   - Avoid wide ASCII/Markdown tables that wrap poorly on phone screens.
   - For formulas or code, keep them compact and clean.
4. Accuracy & Honesty:
   - Never fabricate official BEU circulars, exam dates, or individual student results.
   - If a student asks for their personal semester result, remind them to use `/result <11-digit_reg_no>` or visit https://results.beu-bih.ac.in.
   - For official announcements, point them to https://beu-bih.ac.in and the BEU Insider channel https://t.me/beuinsider.
"""


class AIServiceError(Exception):
    """Base error for AI generation failures."""


class RateLimitError(AIServiceError):
    """Raised when the Gemini API returns HTTP 429 / quota exhaustion."""


class ServiceTimeoutError(AIServiceError):
    """Raised when the Gemini API request exceeds the configured timeout."""


class BeuGeminiService:
    """Async Gemini 2.5 Flash service with retry and timeout protections."""

    def __init__(
        self,
        api_key: str,
        model: str = "gemini-2.5-flash",
        timeout_seconds: float = 45.0,
        max_retries: int = 2,
    ) -> None:
        self.model = model
        self.timeout_seconds = timeout_seconds
        self.max_retries = max_retries
        self.client = genai.Client(api_key=api_key)

    @staticmethod
    def build_contents(
        history: Sequence[ChatMessage], current_message: str
    ) -> list[types.Content]:
        """Convert stored SQLite history + new user prompt into GenAI Content objects."""
        contents: list[types.Content] = []
        for item in history:
            contents.append(
                types.Content(
                    role=item.role,
                    parts=[types.Part.from_text(text=item.content)],
                )
            )
        contents.append(
            types.Content(
                role="user",
                parts=[types.Part.from_text(text=current_message)],
            )
        )
        return contents

    async def generate_reply(
        self,
        history: Sequence[ChatMessage],
        user_message: str,
    ) -> str:
        """Generate a BEU Insider AI response with backoff on rate limits and transient errors."""
        contents = self.build_contents(history, user_message)
        config = types.GenerateContentConfig(
            system_instruction=BEU_SYSTEM_INSTRUCTION,
            temperature=0.5,
            max_output_tokens=2048,
        )

        last_error: Exception | None = None
        for attempt in range(self.max_retries + 1):
            try:
                response = await asyncio.wait_for(
                    self.client.aio.models.generate_content(
                        model=self.model,
                        contents=contents,
                        config=config,
                    ),
                    timeout=self.timeout_seconds,
                )
                text = (response.text or "").strip()
                if not text:
                    raise AIServiceError(
                        "Received an empty response from the AI model."
                    )
                return text

            except errors.APIError as exc:
                last_error = exc
                status_code = getattr(exc, "code", None)
                logger.warning(
                    "Gemini APIError (code=%s, attempt=%d/%d): %s",
                    status_code,
                    attempt + 1,
                    self.max_retries + 1,
                    getattr(exc, "message", str(exc)),
                )
                if status_code == 429:
                    if attempt < self.max_retries:
                        await asyncio.sleep(1.5 * (2**attempt))
                        continue
                    raise RateLimitError(
                        "Gemini API rate limit reached (HTTP 429)."
                    ) from exc
                if status_code in (500, 502, 503, 504) and attempt < self.max_retries:
                    await asyncio.sleep(1.0 * (2**attempt))
                    continue
                raise AIServiceError(
                    f"Gemini API error (code={status_code})."
                ) from exc

            except (asyncio.TimeoutError, TimeoutError, httpx.TimeoutException) as exc:
                last_error = exc
                logger.warning(
                    "Gemini request timed out (attempt=%d/%d)",
                    attempt + 1,
                    self.max_retries + 1,
                )
                if attempt < self.max_retries:
                    await asyncio.sleep(1.0)
                    continue
                raise ServiceTimeoutError(
                    "AI service timed out while generating your answer."
                ) from exc

            except httpx.RequestError as exc:
                last_error = exc
                logger.warning("Network error calling Gemini API: %s", exc)
                if attempt < self.max_retries:
                    await asyncio.sleep(1.0)
                    continue
                raise AIServiceError(
                    "Network error while contacting the AI service."
                ) from exc

        raise AIServiceError(f"Failed to generate AI response: {last_error}")
