"""Entry point for the BEU Insider Telegram Bot."""

from __future__ import annotations

import logging

from telegram import BotCommand, Update
from telegram.ext import (
    Application,
    ApplicationBuilder,
    CallbackQueryHandler,
    CommandHandler,
    MessageHandler,
    filters,
)

from beu_bot.config import BotConfig
from beu_bot.database import BotDatabase
from beu_bot.gemini_service import BeuGeminiService
from beu_bot.handlers import BotHandlers

logging.basicConfig(
    format="%(asctime)s | %(levelname)-8s | %(name)s | %(message)s",
    level=logging.INFO,
)
logging.getLogger("httpx").setLevel(logging.WARNING)
logger = logging.getLogger(__name__)


async def _post_init(application: Application) -> None:
    """Register bot commands in Telegram's command menu on startup."""
    commands = [
        BotCommand("start", "Open BEU Insider main menu"),
        BotCommand("result", "Check BEU result with 11-digit reg no"),
        BotCommand("resources", "Branch-wise syllabus, notes & PYQs"),
        BotCommand("reset", "Clear your conversation memory"),
        BotCommand("help", "Show available commands"),
    ]
    await application.bot.set_my_commands(commands)
    logger.info("Registered Telegram bot command menu.")


def build_application(config: BotConfig) -> Application:
    """Construct and wire the python-telegram-bot v22+ Application."""
    db = BotDatabase(
        db_path=config.db_path,
        max_history=config.max_history_messages,
    )
    db.initialize()

    gemini = BeuGeminiService(
        api_key=config.gemini_api_key,
        model=config.gemini_model,
        timeout_seconds=config.request_timeout_seconds,
    )
    handlers = BotHandlers(config=config, db=db, gemini=gemini)

    application = (
        ApplicationBuilder()
        .token(config.telegram_bot_token)
        .post_init(_post_init)
        .build()
    )

    # Core student commands
    application.add_handler(CommandHandler("start", handlers.start_command))
    application.add_handler(CommandHandler("help", handlers.help_command))
    application.add_handler(CommandHandler("result", handlers.result_command))
    application.add_handler(CommandHandler("resources", handlers.resources_command))
    application.add_handler(CommandHandler("reset", handlers.reset_command))

    # Admin-only commands
    application.add_handler(CommandHandler("stats", handlers.stats_command))
    application.add_handler(CommandHandler("broadcast", handlers.broadcast_command))

    # Inline keyboard callback queries
    application.add_handler(
        CallbackQueryHandler(handlers.callback_query_handler, pattern=r"^(menu|res):")
    )

    # AI Assistant for non-command text messages
    application.add_handler(
        MessageHandler(
            filters.TEXT & ~filters.COMMAND,
            handlers.ai_message_handler,
        )
    )

    application.add_error_handler(handlers.error_handler)
    return application


def main() -> None:
    """Load config and start polling (or webhook if WEBHOOK_URL is set)."""
    config = BotConfig.from_env()
    application = build_application(config)

    if config.webhook_url:
        logger.info(
            "Starting BEU Insider Bot in webhook mode on port %d", config.port
        )
        application.run_webhook(
            listen="0.0.0.0",
            port=config.port,
            webhook_url=config.webhook_url,
            allowed_updates=Update.ALL_TYPES,
            drop_pending_updates=True,
        )
    else:
        logger.info("Starting BEU Insider Bot in polling mode...")
        application.run_polling(
            allowed_updates=Update.ALL_TYPES,
            drop_pending_updates=True,
        )


if __name__ == "__main__":
    main()
