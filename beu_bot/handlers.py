"""Telegram bot command, callback, AI message, and error handlers."""

from __future__ import annotations

import asyncio
import html
import logging

from telegram import Update
from telegram.constants import ParseMode
from telegram.error import BadRequest, Forbidden, RetryAfter, TelegramError
from telegram.ext import ContextTypes

from beu_bot.config import BotConfig
from beu_bot.database import BotDatabase
from beu_bot.gemini_service import (
    AIServiceError,
    BeuGeminiService,
    RateLimitError,
    ServiceTimeoutError,
)
from beu_bot.resources import (
    BRANCH_RESOURCE_DETAILS,
    MENU_SECTION_TEXTS,
    OFFICIAL_CHANNEL_URL,
    build_back_to_menu_keyboard,
    build_resources_keyboard,
    build_result_keyboard,
    build_start_keyboard,
    check_beu_result_portal,
    validate_and_parse_reg_no,
)
from beu_bot.utils import (
    is_admin,
    send_formatted_long_message,
    split_telegram_message,
    typing_action,
)

logger = logging.getLogger(__name__)

WELCOME_TEXT = (
    "👋 <b>Welcome to BEU Insider AI!</b>\n\n"
    "I'm your academic assistant for <b>Bihar Engineering University (BEU)</b> B.Tech students.\n\n"
    "✨ <b>What I can help you with:</b>\n"
    "• 📚 Branch & semester-wise <b>Syllabus</b>\n"
    "• 📝 <b>PYQs</b>, important questions & derivations\n"
    "• 📖 Concise exam-oriented <b>Notes</b> in English, Hindi, or Hinglish\n"
    "• 🎓 Quick <b>BEU Result</b> lookup via <code>/result &lt;11-digit_reg_no&gt;</code>\n\n"
    "💬 <i>Just type any subject doubt below, or tap a button to get started!</i>"
)

HELP_TEXT = (
    "ℹ️ <b>BEU Insider Bot Commands</b>\n\n"
    "• /start — Main menu & quick links\n"
    "• /result &lt;11-digit_reg_no&gt; — Validate registration no. & open BEU Results\n"
    "• /resources — Branch-wise Syllabus, Notes & PYQ links\n"
    "• /reset — Clear your AI conversation memory\n"
    "• /help — Show this help message\n\n"
    "💬 <b>Ask Anything:</b> Send any B.Tech topic or PYQ in English, Hindi, or Hinglish!"
)


class BotHandlers:
    """Encapsulates all Telegram handlers with injected config, DB, and AI services."""

    def __init__(
        self,
        config: BotConfig,
        db: BotDatabase,
        gemini: BeuGeminiService,
    ) -> None:
        self.config = config
        self.db = db
        self.gemini = gemini

    async def _track_user(self, update: Update) -> None:
        user = update.effective_user
        chat = update.effective_chat
        if user and chat:
            await self.db.upsert_user(
                user_id=user.id,
                chat_id=chat.id,
                username=user.username,
                first_name=user.first_name,
            )

    async def start_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle /start with welcome text and inline keyboard menu."""
        await self._track_user(update)
        message = update.effective_message
        if not message:
            return
        await message.reply_text(
            WELCOME_TEXT,
            parse_mode=ParseMode.HTML,
            reply_markup=build_start_keyboard(),
            disable_web_page_preview=True,
        )

    async def help_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle /help command."""
        await self._track_user(update)
        message = update.effective_message
        if not message:
            return
        await message.reply_text(
            HELP_TEXT,
            parse_mode=ParseMode.HTML,
            disable_web_page_preview=True,
        )

    async def resources_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle /resources to display branch-wise BEU links."""
        await self._track_user(update)
        message = update.effective_message
        if not message:
            return
        await message.reply_text(
            "📂 <b>BEU Insider — Branch-Wise Resources</b>\n\n"
            "Select your B.Tech branch below for Syllabus, Notes, and PYQs, "
            f"or join {OFFICIAL_CHANNEL_URL} for direct PDFs:",
            parse_mode=ParseMode.HTML,
            reply_markup=build_resources_keyboard(),
            disable_web_page_preview=True,
        )

    async def result_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle /result <11-digit_reg_no> validation and BEU result portal lookup."""
        await self._track_user(update)
        message = update.effective_message
        if not message:
            return

        if not context.args:
            await message.reply_text(
                "🎓 <b>BEU Semester Result Lookup</b>\n\n"
                "Please provide your <b>11-digit BEU Registration Number</b>.\n"
                "Usage: <code>/result 22105128001</code>",
                parse_mode=ParseMode.HTML,
                reply_markup=build_result_keyboard(),
                disable_web_page_preview=True,
            )
            return

        raw_reg_no = context.args[0]
        reg_info = validate_and_parse_reg_no(raw_reg_no)
        if reg_info is None:
            safe_input = html.escape(raw_reg_no.strip()[:30])
            await message.reply_text(
                f"❌ <b>Invalid Registration Number:</b> <code>{safe_input}</code>\n\n"
                "A valid BEU registration number must contain <b>exactly 11 digits</b> "
                "(numbers only).\n"
                "Example: <code>/result 22105128001</code>",
                parse_mode=ParseMode.HTML,
            )
            return

        async with typing_action(update.effective_chat):
            portal_status = await check_beu_result_portal(reg_info.reg_no)

        status_icon = "🟢" if portal_status.portal_reachable else "🟠"
        response_text = (
            "🎓 <b>BEU Registration Verified</b>\n\n"
            f"• <b>Registration No:</b> <code>{reg_info.reg_no}</code>\n"
            f"• <b>Admission Batch:</b> {reg_info.admission_year}\n"
            f"• <b>Branch:</b> {html.escape(reg_info.branch_name)}\n"
            f"• <b>College Code:</b> {reg_info.college_code}\n\n"
            f"{status_icon} <b>Portal Status:</b> {html.escape(portal_status.detail)}\n\n"
            "📋 <b>How to view your marksheet:</b>\n"
            "1. Tap <b>Open BEU Results Portal</b> below.\n"
            "2. Select your B.Tech Semester examination link.\n"
            f"3. Enter <code>{reg_info.reg_no}</code> and submit to view SGPA/CGPA."
        )
        await message.reply_text(
            response_text,
            parse_mode=ParseMode.HTML,
            reply_markup=build_result_keyboard(),
            disable_web_page_preview=True,
        )

    async def reset_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle /reset to clear the chat's short-term conversation memory."""
        await self._track_user(update)
        chat = update.effective_chat
        message = update.effective_message
        if not chat or not message:
            return

        deleted_count = await self.db.clear_history(chat.id)
        await message.reply_text(
            f"🧹 Conversation history cleared ({deleted_count} messages removed).\n"
            "You can start a fresh study topic anytime!"
        )

    async def stats_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Admin-only /stats command."""
        await self._track_user(update)
        user = update.effective_user
        message = update.effective_message
        if not message:
            return

        if not is_admin(user.id if user else None, self.config.admin_user_ids):
            await message.reply_text("⛔ You are not authorized to use this admin command.")
            return

        stats = await self.db.get_stats()
        await message.reply_text(
            "📊 <b>BEU Insider Bot Statistics</b>\n\n"
            f"• <b>Total Unique Users:</b> {stats.total_users}\n"
            f"• <b>Active Users (Last 24h):</b> {stats.active_last_24h}\n"
            f"• <b>Chats With Memory:</b> {stats.active_chats}\n"
            f"• <b>Stored Context Messages:</b> {stats.total_messages}",
            parse_mode=ParseMode.HTML,
        )

    async def broadcast_command(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Admin-only /broadcast <message> command."""
        await self._track_user(update)
        user = update.effective_user
        message = update.effective_message
        if not message:
            return

        if not is_admin(user.id if user else None, self.config.admin_user_ids):
            await message.reply_text("⛔ You are not authorized to use this admin command.")
            return

        raw_text = message.text or ""
        # Preserve multi-line announcement text after '/broadcast' or '/broadcast@BotName'
        parts = raw_text.split(maxsplit=1)
        announcement = parts[1].strip() if len(parts) > 1 else ""
        if not announcement:
            await message.reply_text(
                "Usage: <code>/broadcast &lt;message&gt;</code>",
                parse_mode=ParseMode.HTML,
            )
            return

        target_chat_ids = await self.db.get_all_broadcast_targets()
        if not target_chat_ids:
            await message.reply_text("No registered users found in the database yet.")
            return

        header = "📢 <b>BEU Insider Announcement</b>\n\n"
        formatted_body = f"{header}{html.escape(announcement)}"
        broadcast_chunks = split_telegram_message(formatted_body)

        sent_count = 0
        failed_count = 0
        status_msg = await message.reply_text(
            f"🚀 Broadcasting announcement to {len(target_chat_ids)} users..."
        )

        for chat_id in target_chat_ids:
            delivered = await self._send_broadcast_to_chat(
                context, chat_id, broadcast_chunks
            )
            if delivered:
                sent_count += 1
            else:
                failed_count += 1
            await asyncio.sleep(0.05)

        await status_msg.edit_text(
            "✅ <b>Broadcast Complete</b>\n\n"
            f"• <b>Delivered:</b> {sent_count}\n"
            f"• <b>Failed / Blocked:</b> {failed_count}\n"
            f"• <b>Total Users:</b> {len(target_chat_ids)}",
            parse_mode=ParseMode.HTML,
        )

    async def _send_broadcast_to_chat(
        self,
        context: ContextTypes.DEFAULT_TYPE,
        chat_id: int,
        chunks: list[str],
    ) -> bool:
        for chunk in chunks:
            for attempt in range(2):
                try:
                    await context.bot.send_message(
                        chat_id=chat_id,
                        text=chunk,
                        parse_mode=ParseMode.HTML,
                        disable_web_page_preview=True,
                    )
                    break
                except RetryAfter as exc:
                    if attempt == 0:
                        await asyncio.sleep(float(exc.retry_after) + 0.5)
                        continue
                    return False
                except (Forbidden, BadRequest):
                    return False
                except TelegramError as exc:
                    logger.warning("Broadcast error for chat %s: %s", chat_id, exc)
                    return False
        return True

    async def callback_query_handler(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle inline keyboard button presses from /start and /resources."""
        query = update.callback_query
        if not query:
            return
        await query.answer()
        await self._track_user(update)

        data = query.data or ""
        if data == "menu:home":
            await query.edit_message_text(
                WELCOME_TEXT,
                parse_mode=ParseMode.HTML,
                reply_markup=build_start_keyboard(),
                disable_web_page_preview=True,
            )
            return

        if data.startswith("menu:"):
            section = data.split(":", maxsplit=1)[1]
            text = MENU_SECTION_TEXTS.get(section)
            if text:
                markup = (
                    build_result_keyboard()
                    if section == "results"
                    else build_back_to_menu_keyboard()
                )
                await query.edit_message_text(
                    text,
                    parse_mode=ParseMode.HTML,
                    reply_markup=markup,
                    disable_web_page_preview=True,
                )
            return

        if data.startswith("res:"):
            branch_key = data.split(":", maxsplit=1)[1]
            details = BRANCH_RESOURCE_DETAILS.get(branch_key)
            if details:
                await query.edit_message_text(
                    details,
                    parse_mode=ParseMode.HTML,
                    reply_markup=build_resources_keyboard(),
                    disable_web_page_preview=True,
                )

    async def ai_message_handler(
        self, update: Update, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Handle student text messages with BEU Insider AI (gemini-2.5-flash)."""
        await self._track_user(update)
        message = update.effective_message
        chat = update.effective_chat
        if not message or not chat or not message.text:
            return

        user_text = message.text.strip()
        if not user_text:
            return

        try:
            history = await self.db.get_history(chat.id)
            async with typing_action(chat):
                reply_text = await self.gemini.generate_reply(history, user_text)

            await self.db.add_message(chat.id, "user", user_text)
            await self.db.add_message(chat.id, "model", reply_text)
            await send_formatted_long_message(message, reply_text)

        except RateLimitError:
            await message.reply_text(
                "⏳ AI service is experiencing high traffic right now (rate limit reached). "
                "Please wait a few seconds and try your question again."
            )
        except ServiceTimeoutError:
            await message.reply_text(
                "⏱️ The AI took too long to respond due to a network timeout. "
                "Please try asking again or break your doubt into a shorter question."
            )
        except AIServiceError as exc:
            logger.error("AI generation failed for chat %s: %s", chat.id, exc)
            await message.reply_text(
                "⚠️ Sorry, I encountered a temporary error reaching the AI service. "
                "Please try again shortly."
            )

    async def error_handler(
        self, update: object, context: ContextTypes.DEFAULT_TYPE
    ) -> None:
        """Global error handler to log unexpected exceptions cleanly."""
        logger.exception("Unhandled exception while processing update %s", update, exc_info=context.error)
