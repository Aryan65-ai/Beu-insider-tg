"""Utility helpers for message splitting, formatting, typing indicator, and admin checks."""

from __future__ import annotations

import asyncio
import html
import logging
import re
from contextlib import asynccontextmanager
from typing import AsyncIterator

from telegram import Chat, Message
from telegram.constants import ChatAction, ParseMode
from telegram.error import BadRequest, TelegramError

logger = logging.getLogger(__name__)

TELEGRAM_MAX_MESSAGE_LENGTH = 4096

_CODE_BLOCK_RE = re.compile(r"```(?:[a-zA-Z0-9_+-]+)?\n?(.*?)```", re.DOTALL)
_INLINE_CODE_RE = re.compile(r"`([^`\n]+)`")
_BOLD_RE = re.compile(r"\*\*(.+?)\*\*", re.DOTALL)
_HEADING_RE = re.compile(r"(?m)^#{1,6}\s+(.+)$")


def is_admin(user_id: int | None, admin_ids: frozenset[int]) -> bool:
    """Return True strictly when user_id is in the pre-authorized admin set."""
    return user_id is not None and user_id in admin_ids


def split_telegram_message(
    text: str, max_length: int = TELEGRAM_MAX_MESSAGE_LENGTH
) -> list[str]:
    """Split text safely into chunks not exceeding max_length characters."""
    if max_length <= 0:
        raise ValueError("max_length must be positive")

    cleaned = text.strip()
    if not cleaned:
        return []

    if len(cleaned) <= max_length:
        return [cleaned]

    chunks: list[str] = []
    remaining = cleaned

    while len(remaining) > max_length:
        window = remaining[:max_length]
        split_at = -1

        # Prefer natural boundaries in descending order
        for sep in ("\n\n", "\n", ". ", " "):
            idx = window.rfind(sep)
            if idx > max_length // 3:
                split_at = idx + (1 if sep == ". " else 0)
                break

        if split_at <= 0:
            split_at = max_length

        chunk = remaining[:split_at].rstrip()
        if chunk:
            chunks.append(chunk)
        remaining = remaining[split_at:].lstrip()

    if remaining:
        chunks.append(remaining)

    return chunks


def markdown_to_telegram_html(text: str) -> str:
    """Convert common Markdown constructs to safe Telegram HTML."""
    # Extract code blocks first so inner characters are escaped cleanly without bold replacement
    placeholders: dict[str, str] = {}

    def _store_code_block(match: re.Match[str]) -> str:
        token = f"@@CODEBLOCK{len(placeholders)}@@"
        code_body = html.escape(match.group(1).strip("\n"))
        placeholders[token] = f"<pre><code>{code_body}</code></pre>"
        return token

    def _store_inline_code(match: re.Match[str]) -> str:
        token = f"@@INLINECODE{len(placeholders)}@@"
        code_body = html.escape(match.group(1))
        placeholders[token] = f"<code>{code_body}</code>"
        return token

    working = _CODE_BLOCK_RE.sub(_store_code_block, text)
    working = _INLINE_CODE_RE.sub(_store_inline_code, working)

    escaped = html.escape(working)
    escaped = _HEADING_RE.sub(r"<b>\1</b>", escaped)
    escaped = _BOLD_RE.sub(r"<b>\1</b>", escaped)

    for token, replacement in placeholders.items():
        escaped = escaped.replace(token, replacement)

    return escaped


async def send_formatted_long_message(
    target_message: Message,
    text: str,
    max_length: int = TELEGRAM_MAX_MESSAGE_LENGTH,
) -> list[Message]:
    """Send text across multiple messages if >4096 chars, using HTML with plain-text fallback."""
    # Leave slight headroom for HTML tags when converting per chunk
    raw_chunks = split_telegram_message(text, max_length=min(max_length, 3800))
    if not raw_chunks:
        return []

    sent_messages: list[Message] = []
    for chunk in raw_chunks:
        html_chunk = markdown_to_telegram_html(chunk)
        if len(html_chunk) <= max_length:
            try:
                sent = await target_message.reply_text(
                    html_chunk,
                    parse_mode=ParseMode.HTML,
                    disable_web_page_preview=True,
                )
                sent_messages.append(sent)
                continue
            except BadRequest as exc:
                logger.debug("HTML parse fallback for chunk: %s", exc)

        # Fallback: split raw chunk strictly at max_length and send as plain text
        for plain_part in split_telegram_message(chunk, max_length=max_length):
            sent = await target_message.reply_text(
                plain_part,
                disable_web_page_preview=True,
            )
            sent_messages.append(sent)

    return sent_messages


@asynccontextmanager
async def typing_action(chat: Chat | None, interval: float = 4.0) -> AsyncIterator[None]:
    """Continuously show Telegram 'typing...' action while a long operation runs."""
    if chat is None:
        yield
        return

    stop_event = asyncio.Event()

    async def _keep_typing() -> None:
        while not stop_event.is_set():
            try:
                await chat.send_action(action=ChatAction.TYPING)
            except TelegramError as exc:
                logger.debug("Failed to send typing chat action: %s", exc)
                break
            try:
                await asyncio.wait_for(stop_event.wait(), timeout=interval)
            except asyncio.TimeoutError:
                continue

    task = asyncio.create_task(_keep_typing())
    try:
        yield
    finally:
        stop_event.set()
        task.cancel()
        try:
            await task
        except asyncio.CancelledError:
            pass
