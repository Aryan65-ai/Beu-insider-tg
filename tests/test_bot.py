"""Unit tests for the BEU Insider Telegram bot."""

from __future__ import annotations

import asyncio
import importlib
import os
import sys
import tempfile
import types as py_types
import unittest
from pathlib import Path
from unittest.mock import AsyncMock, MagicMock, patch


def _install_optional_stubs() -> None:
    """Install lightweight stubs only if third-party bot packages are absent."""
    if "dotenv" not in sys.modules:
        try:
            import dotenv  # noqa: F401
        except ImportError:
            dotenv_mod = py_types.ModuleType("dotenv")
            dotenv_mod.load_dotenv = lambda *a, **kw: False
            sys.modules["dotenv"] = dotenv_mod

    if "httpx" not in sys.modules:
        try:
            import httpx  # noqa: F401
        except ImportError:
            httpx_mod = py_types.ModuleType("httpx")

            class TimeoutException(Exception):
                pass

            class RequestError(Exception):
                pass

            class Timeout:
                def __init__(self, *a, **kw):
                    pass

            class AsyncClient:
                def __init__(self, *a, **kw):
                    pass

                async def __aenter__(self):
                    return self

                async def __aexit__(self, *a):
                    return False

                async def get(self, *a, **kw):
                    resp = MagicMock()
                    resp.status_code = 200
                    return resp

            httpx_mod.TimeoutException = TimeoutException
            httpx_mod.RequestError = RequestError
            httpx_mod.Timeout = Timeout
            httpx_mod.AsyncClient = AsyncClient
            sys.modules["httpx"] = httpx_mod

    if "google.genai" not in sys.modules:
        try:
            from google import genai  # noqa: F401
        except ImportError:
            google_mod = sys.modules.get("google") or py_types.ModuleType("google")
            genai_mod = py_types.ModuleType("google.genai")
            errors_mod = py_types.ModuleType("google.genai.errors")
            types_mod = py_types.ModuleType("google.genai.types")

            class APIError(Exception):
                def __init__(self, code=500, message="API Error"):
                    super().__init__(message)
                    self.code = code
                    self.message = message

            class Part:
                @staticmethod
                def from_text(text: str):
                    return {"text": text}

            class Content:
                def __init__(self, role: str, parts: list):
                    self.role = role
                    self.parts = parts

            class GenerateContentConfig:
                def __init__(self, **kwargs):
                    self.kwargs = kwargs

            class Client:
                def __init__(self, api_key: str | None = None):
                    self.api_key = api_key
                    self.aio = MagicMock()

            errors_mod.APIError = APIError
            types_mod.Part = Part
            types_mod.Content = Content
            types_mod.GenerateContentConfig = GenerateContentConfig
            genai_mod.Client = Client
            genai_mod.errors = errors_mod
            genai_mod.types = types_mod
            google_mod.genai = genai_mod

            sys.modules["google"] = google_mod
            sys.modules["google.genai"] = genai_mod
            sys.modules["google.genai.errors"] = errors_mod
            sys.modules["google.genai.types"] = types_mod

    if "telegram" not in sys.modules:
        try:
            import telegram  # noqa: F401
        except ImportError:
            tg_mod = py_types.ModuleType("telegram")
            tg_const = py_types.ModuleType("telegram.constants")
            tg_err = py_types.ModuleType("telegram.error")
            tg_ext = py_types.ModuleType("telegram.ext")

            class InlineKeyboardButton:
                def __init__(self, text, callback_data=None, url=None):
                    self.text = text
                    self.callback_data = callback_data
                    self.url = url

            class InlineKeyboardMarkup:
                def __init__(self, inline_keyboard):
                    self.inline_keyboard = inline_keyboard

            class ChatAction:
                TYPING = "typing"

            class ParseMode:
                HTML = "HTML"

            class TelegramError(Exception):
                pass

            class BadRequest(TelegramError):
                pass

            class Forbidden(TelegramError):
                pass

            class RetryAfter(TelegramError):
                def __init__(self, retry_after=1):
                    super().__init__(f"Retry after {retry_after}")
                    self.retry_after = retry_after

            class ContextTypes:
                DEFAULT_TYPE = object

            tg_mod.InlineKeyboardButton = InlineKeyboardButton
            tg_mod.InlineKeyboardMarkup = InlineKeyboardMarkup
            tg_mod.Update = object
            tg_mod.Chat = object
            tg_mod.Message = object
            tg_mod.BotCommand = object
            tg_const.ChatAction = ChatAction
            tg_const.ParseMode = ParseMode
            tg_err.TelegramError = TelegramError
            tg_err.BadRequest = BadRequest
            tg_err.Forbidden = Forbidden
            tg_err.RetryAfter = RetryAfter
            tg_ext.ContextTypes = ContextTypes

            sys.modules["telegram"] = tg_mod
            sys.modules["telegram.constants"] = tg_const
            sys.modules["telegram.error"] = tg_err
            sys.modules["telegram.ext"] = tg_ext


_install_optional_stubs()

from beu_bot.config import BotConfig, _parse_admin_ids
from beu_bot.database import BotDatabase
from beu_bot.gemini_service import (
    BeuGeminiService,
    RateLimitError,
    ServiceTimeoutError,
)
from beu_bot.handlers import BotHandlers
from beu_bot.resources import validate_and_parse_reg_no
from beu_bot.utils import (
    is_admin,
    markdown_to_telegram_html,
    split_telegram_message,
)
from google.genai import errors as genai_errors


class TestConfig(unittest.TestCase):
    def test_parse_admin_ids(self) -> None:
        self.assertEqual(_parse_admin_ids("111, 222 ,333"), frozenset({111, 222, 333}))
        self.assertEqual(_parse_admin_ids(""), frozenset())
        with self.assertRaises(ValueError):
            _parse_admin_ids("111,not_an_id")

    def test_from_env_requires_tokens(self) -> None:
        with patch.dict(os.environ, {}, clear=True):
            with self.assertRaises(RuntimeError):
                BotConfig.from_env()


class TestDatabaseMemory(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp_dir = tempfile.TemporaryDirectory()
        self.db_file = str(Path(self.tmp_dir.name) / "test_beu.db")
        self.db = BotDatabase(db_path=self.db_file, max_history=15)
        self.db.initialize()

    def tearDown(self) -> None:
        self.tmp_dir.cleanup()

    def test_retains_last_15_messages_per_chat(self) -> None:
        async def _run() -> None:
            for i in range(1, 21):
                role = "user" if i % 2 == 1 else "model"
                await self.db.add_message(chat_id=1001, role=role, content=f"msg-{i}")
            await self.db.add_message(chat_id=2002, role="user", content="other-chat")

            history = await self.db.get_history(1001)
            self.assertEqual(len(history), 15)
            self.assertEqual(history[0].content, "msg-6")
            self.assertEqual(history[-1].content, "msg-20")

            cleared = await self.db.clear_history(1001)
            self.assertEqual(cleared, 15)
            self.assertEqual(await self.db.get_history(1001), [])
            self.assertEqual(len(await self.db.get_history(2002)), 1)

        asyncio.run(_run())

    def test_user_tracking_and_stats(self) -> None:
        async def _run() -> None:
            await self.db.upsert_user(10, 10, "student1", "Aryan")
            await self.db.upsert_user(20, 20, "student2", "Priya")
            await self.db.upsert_user(10, 10, "student1_new", "Aryan")

            targets = await self.db.get_all_broadcast_targets()
            self.assertEqual(targets, [10, 20])

            stats = await self.db.get_stats()
            self.assertEqual(stats.total_users, 2)
            self.assertEqual(stats.active_last_24h, 2)

        asyncio.run(_run())


class TestResourcesAndUtils(unittest.TestCase):
    def test_reg_no_validation(self) -> None:
        valid = validate_and_parse_reg_no("22105128001")
        self.assertIsNotNone(valid)
        assert valid is not None
        self.assertEqual(valid.admission_year, "2022")
        self.assertEqual(valid.branch_code, "105")
        self.assertIn("Computer Science", valid.branch_name)
        self.assertEqual(valid.college_code, "128")

        self.assertIsNone(validate_and_parse_reg_no("2210512800"))  # 10 digits
        self.assertIsNone(validate_and_parse_reg_no("221051280012"))  # 12 digits
        self.assertIsNone(validate_and_parse_reg_no("22105ABC001"))  # non-numeric

    def test_split_telegram_message_respects_limit(self) -> None:
        long_text = ("BEU exam revision point.\n\n" * 400).strip()
        chunks = split_telegram_message(long_text, max_length=4096)
        self.assertGreater(len(chunks), 1)
        for chunk in chunks:
            self.assertLessEqual(len(chunk), 4096)
        self.assertEqual("\n\n".join(chunks).replace("\n\n", ""), long_text.replace("\n\n", ""))

    def test_markdown_to_html_escapes_unsafe_chars(self) -> None:
        rendered = markdown_to_telegram_html("**Note:** x < y & `a + b`")
        self.assertIn("<b>Note:</b>", rendered)
        self.assertIn("x &lt; y &amp;", rendered)
        self.assertIn("<code>a + b</code>", rendered)

    def test_is_admin(self) -> None:
        admins = frozenset({999, 888})
        self.assertTrue(is_admin(999, admins))
        self.assertFalse(is_admin(123, admins))
        self.assertFalse(is_admin(None, admins))


class TestGeminiAndAdminHandlers(unittest.TestCase):
    def test_gemini_rate_limit_and_timeout(self) -> None:
        async def _run() -> None:
            service = BeuGeminiService(
                api_key="test-key",
                timeout_seconds=0.1,
                max_retries=0,
            )
            service.client.aio.models.generate_content = AsyncMock(
                side_effect=genai_errors.APIError(code=429, message="Quota exceeded")
            )
            with self.assertRaises(RateLimitError):
                await service.generate_reply([], "Explain DBMS normalization")

            service.client.aio.models.generate_content = AsyncMock(
                side_effect=asyncio.TimeoutError()
            )
            with self.assertRaises(ServiceTimeoutError):
                await service.generate_reply([], "Explain OS deadlock")

        asyncio.run(_run())

    def test_admin_restriction_and_broadcast(self) -> None:
        async def _run() -> None:
            with tempfile.TemporaryDirectory() as tmp_dir:
                db = BotDatabase(db_path=str(Path(tmp_dir) / "test.db"))
                db.initialize()
                await db.upsert_user(101, 101, "stu1", "Student 1")
                await db.upsert_user(102, 102, "stu2", "Student 2")

                config = BotConfig(
                    telegram_bot_token="token",
                    gemini_api_key="gemini",
                    admin_user_ids=frozenset({777}),
                )
                gemini = MagicMock(spec=BeuGeminiService)
                handlers = BotHandlers(config=config, db=db, gemini=gemini)

                # Non-admin blocked from /stats
                non_admin_update = MagicMock()
                non_admin_update.effective_user.id = 101
                non_admin_update.effective_user.username = "stu1"
                non_admin_update.effective_user.first_name = "Student 1"
                non_admin_update.effective_chat.id = 101
                non_admin_update.effective_message.reply_text = AsyncMock()
                await handlers.stats_command(non_admin_update, MagicMock())
                non_admin_update.effective_message.reply_text.assert_awaited_once()
                self.assertIn(
                    "not authorized",
                    non_admin_update.effective_message.reply_text.call_args.args[0].lower(),
                )

                # Admin can /broadcast to all unique users
                admin_update = MagicMock()
                admin_update.effective_user.id = 777
                admin_update.effective_user.username = "admin"
                admin_update.effective_user.first_name = "Admin"
                admin_update.effective_chat.id = 777
                admin_update.effective_message.text = "/broadcast Exam schedule updated!"
                status_msg = MagicMock()
                status_msg.edit_text = AsyncMock()
                admin_update.effective_message.reply_text = AsyncMock(
                    return_value=status_msg
                )

                context = MagicMock()
                context.bot.send_message = AsyncMock()
                await handlers.broadcast_command(admin_update, context)

                # 2 existing users + admin tracked on command = 3 unique users
                self.assertEqual(context.bot.send_message.await_count, 3)
                status_msg.edit_text.assert_awaited_once()

        asyncio.run(_run())


if __name__ == "__main__":
    unittest.main()
