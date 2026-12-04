"""SQLite persistence for user tracking and 15-message conversation memory."""

from __future__ import annotations

import asyncio
import sqlite3
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path


@dataclass(frozen=True)
class ChatMessage:
    """Single message turn stored in SQLite."""

    role: str  # "user" or "model"
    content: str
    created_at: str


@dataclass(frozen=True)
class BotStats:
    """Aggregated bot usage statistics for admins."""

    total_users: int
    active_last_24h: int
    total_messages: int
    active_chats: int


class BotDatabase:
    """Thread-safe SQLite storage wrapper with async helpers."""

    def __init__(self, db_path: str = "beu_bot.db", max_history: int = 15) -> None:
        self.db_path = db_path
        self.max_history = max_history

    def _connect(self) -> sqlite3.Connection:
        conn = sqlite3.connect(self.db_path, timeout=15.0)
        conn.row_factory = sqlite3.Row
        conn.execute("PRAGMA journal_mode=WAL;")
        conn.execute("PRAGMA foreign_keys=ON;")
        return conn

    def initialize(self) -> None:
        """Create database tables and indexes if they do not exist."""
        db_parent = Path(self.db_path).parent
        if str(db_parent) not in ("", "."):
            db_parent.mkdir(parents=True, exist_ok=True)

        with self._connect() as conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY,
                    chat_id INTEGER NOT NULL,
                    username TEXT,
                    first_name TEXT,
                    created_at TEXT NOT NULL,
                    last_seen_at TEXT NOT NULL
                );
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    chat_id INTEGER NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('user', 'model')),
                    content TEXT NOT NULL,
                    created_at TEXT NOT NULL
                );
                """
            )
            conn.execute(
                """
                CREATE INDEX IF NOT EXISTS idx_messages_chat_id_id
                ON messages (chat_id, id DESC);
                """
            )
            conn.commit()

    def _upsert_user_sync(
        self,
        user_id: int,
        chat_id: int,
        username: str | None,
        first_name: str | None,
    ) -> None:
        now_iso = datetime.now(timezone.utc).isoformat()
        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO users (user_id, chat_id, username, first_name, created_at, last_seen_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(user_id) DO UPDATE SET
                    chat_id = excluded.chat_id,
                    username = excluded.username,
                    first_name = excluded.first_name,
                    last_seen_at = excluded.last_seen_at;
                """,
                (user_id, chat_id, username, first_name, now_iso, now_iso),
            )
            conn.commit()

    async def upsert_user(
        self,
        user_id: int,
        chat_id: int,
        username: str | None,
        first_name: str | None,
    ) -> None:
        await asyncio.to_thread(
            self._upsert_user_sync, user_id, chat_id, username, first_name
        )

    def _add_message_sync(self, chat_id: int, role: str, content: str) -> None:
        if role not in ("user", "model"):
            raise ValueError(f"Unsupported role '{role}'")
        now_iso = datetime.now(timezone.utc).isoformat()
        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO messages (chat_id, role, content, created_at)
                VALUES (?, ?, ?, ?);
                """,
                (chat_id, role, content, now_iso),
            )
            # Retain only the most recent max_history messages per chat_id
            conn.execute(
                """
                DELETE FROM messages
                WHERE chat_id = ?
                  AND id NOT IN (
                      SELECT id FROM messages
                      WHERE chat_id = ?
                      ORDER BY id DESC
                      LIMIT ?
                  );
                """,
                (chat_id, chat_id, self.max_history),
            )
            conn.commit()

    async def add_message(self, chat_id: int, role: str, content: str) -> None:
        await asyncio.to_thread(self._add_message_sync, chat_id, role, content)

    def _get_history_sync(self, chat_id: int) -> list[ChatMessage]:
        with self._connect() as conn:
            rows = conn.execute(
                """
                SELECT role, content, created_at
                FROM messages
                WHERE chat_id = ?
                ORDER BY id DESC
                LIMIT ?;
                """,
                (chat_id, self.max_history),
            ).fetchall()

        # Reverse so messages are ordered oldest -> newest for Gemini multi-turn context
        return [
            ChatMessage(
                role=row["role"],
                content=row["content"],
                created_at=row["created_at"],
            )
            for row in reversed(rows)
        ]

    async def get_history(self, chat_id: int) -> list[ChatMessage]:
        return await asyncio.to_thread(self._get_history_sync, chat_id)

    def _clear_history_sync(self, chat_id: int) -> int:
        with self._connect() as conn:
            cursor = conn.execute(
                "DELETE FROM messages WHERE chat_id = ?;", (chat_id,)
            )
            conn.commit()
            return cursor.rowcount

    async def clear_history(self, chat_id: int) -> int:
        return await asyncio.to_thread(self._clear_history_sync, chat_id)

    def _get_all_broadcast_targets_sync(self) -> list[int]:
        with self._connect() as conn:
            rows = conn.execute(
                "SELECT DISTINCT chat_id FROM users ORDER BY created_at ASC;"
            ).fetchall()
        return [int(row["chat_id"]) for row in rows]

    async def get_all_broadcast_targets(self) -> list[int]:
        return await asyncio.to_thread(self._get_all_broadcast_targets_sync)

    def _get_stats_sync(self) -> BotStats:
        with self._connect() as conn:
            total_users = conn.execute("SELECT COUNT(*) FROM users;").fetchone()[0]
            active_last_24h = conn.execute(
                """
                SELECT COUNT(*) FROM users
                WHERE julianday(last_seen_at) >= julianday('now', '-1 day');
                """
            ).fetchone()[0]
            total_messages = conn.execute(
                "SELECT COUNT(*) FROM messages;"
            ).fetchone()[0]
            active_chats = conn.execute(
                "SELECT COUNT(DISTINCT chat_id) FROM messages;"
            ).fetchone()[0]

        return BotStats(
            total_users=int(total_users),
            active_last_24h=int(active_last_24h),
            total_messages=int(total_messages),
            active_chats=int(active_chats),
        )

    async def get_stats(self) -> BotStats:
        return await asyncio.to_thread(self._get_stats_sync)
