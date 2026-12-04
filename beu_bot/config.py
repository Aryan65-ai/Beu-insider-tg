"""Configuration loader for the BEU Insider Telegram Bot."""

from __future__ import annotations

import os
from dataclasses import dataclass

from dotenv import load_dotenv

load_dotenv()


def _parse_admin_ids(raw_value: str) -> frozenset[int]:
    """Parse comma-separated Telegram user IDs into a frozenset of ints."""
    admin_ids: set[int] = set()
    for part in raw_value.split(","):
        cleaned = part.strip()
        if not cleaned:
            continue
        try:
            admin_ids.add(int(cleaned))
        except ValueError as exc:
            raise ValueError(
                f"Invalid Telegram user ID '{cleaned}' in ADMIN_USER_IDS; expected integer."
            ) from exc
    return frozenset(admin_ids)


@dataclass(frozen=True)
class BotConfig:
    """Immutable runtime configuration loaded from environment variables."""

    telegram_bot_token: str
    gemini_api_key: str
    admin_user_ids: frozenset[int]
    db_path: str = "beu_bot.db"
    gemini_model: str = "gemini-2.5-flash"
    max_history_messages: int = 15
    request_timeout_seconds: float = 45.0
    webhook_url: str | None = None
    port: int = 8080

    @classmethod
    def from_env(cls) -> BotConfig:
        """Load and validate configuration from environment variables."""
        telegram_token = os.getenv("TELEGRAM_BOT_TOKEN", "").strip()
        if not telegram_token:
            raise RuntimeError(
                "Missing required environment variable: TELEGRAM_BOT_TOKEN"
            )

        gemini_key = os.getenv("GEMINI_API_KEY", "").strip()
        if not gemini_key:
            raise RuntimeError(
                "Missing required environment variable: GEMINI_API_KEY"
            )

        admin_raw = os.getenv("ADMIN_USER_IDS", "")
        admin_ids = _parse_admin_ids(admin_raw)

        db_path = os.getenv("DB_PATH", "beu_bot.db").strip() or "beu_bot.db"
        gemini_model = (
            os.getenv("GEMINI_MODEL", "gemini-2.5-flash").strip() or "gemini-2.5-flash"
        )
        max_history = int(os.getenv("MAX_HISTORY_MESSAGES", "15"))
        timeout_seconds = float(os.getenv("REQUEST_TIMEOUT_SECONDS", "45.0"))
        webhook_url = os.getenv("WEBHOOK_URL", "").strip() or None
        port = int(os.getenv("PORT", "8080"))

        return cls(
            telegram_bot_token=telegram_token,
            gemini_api_key=gemini_key,
            admin_user_ids=admin_ids,
            db_path=db_path,
            gemini_model=gemini_model,
            max_history_messages=max(1, max_history),
            request_timeout_seconds=max(5.0, timeout_seconds),
            webhook_url=webhook_url,
            port=port,
        )
