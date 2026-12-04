"""BEU academic resources, registration validation, result portal checks, and keyboards."""

from __future__ import annotations

import logging
import re
from dataclasses import dataclass

import httpx
from telegram import InlineKeyboardButton, InlineKeyboardMarkup

logger = logging.getLogger(__name__)

OFFICIAL_CHANNEL_URL = "https://t.me/beuinsider"
BEU_MAIN_URL = "https://beu-bih.ac.in"
BEU_RESULTS_URL = "https://results.beu-bih.ac.in"
BEU_SYLLABUS_URL = "https://beu-bih.ac.in/BEU/Academics/Syllabus"

REG_NO_PATTERN = re.compile(r"^\d{11}$")

# Common Bihar Engineering University B.Tech branch codes (digits 3-5 of 11-digit reg no)
BEU_BRANCH_CODES: dict[str, str] = {
    "101": "Civil Engineering (CE)",
    "102": "Mechanical Engineering (ME)",
    "103": "Electrical Engineering (EE)",
    "104": "Electronics & Communication Engineering (ECE)",
    "105": "Computer Science & Engineering (CSE)",
    "106": "Information Technology (IT)",
    "107": "Leather Technology",
    "108": "Biotechnology",
    "110": "Electrical & Electronics Engineering (EEE)",
    "151": "CSE (Artificial Intelligence & Machine Learning)",
    "152": "CSE (Data Science)",
    "153": "CSE (Cyber Security)",
    "154": "CSE (IoT)",
    "155": "CSE (Networks)",
}


@dataclass(frozen=True)
class RegistrationInfo:
    """Decoded components of an 11-digit BEU registration number."""

    reg_no: str
    admission_year: str
    branch_code: str
    branch_name: str
    college_code: str
    serial_no: str


@dataclass(frozen=True)
class ResultPortalCheck:
    """Outcome of checking the live BEU results portal."""

    portal_reachable: bool
    status_code: int | None
    portal_url: str
    detail: str


def validate_and_parse_reg_no(raw_reg_no: str) -> RegistrationInfo | None:
    """Validate an 11-digit BEU registration number and decode its fields."""
    cleaned = raw_reg_no.strip()
    if not REG_NO_PATTERN.fullmatch(cleaned):
        return None

    year_suffix = cleaned[0:2]
    branch_code = cleaned[2:5]
    college_code = cleaned[5:8]
    serial_no = cleaned[8:11]
    branch_name = BEU_BRANCH_CODES.get(
        branch_code, f"BEU B.Tech Branch (Code {branch_code})"
    )

    return RegistrationInfo(
        reg_no=cleaned,
        admission_year=f"20{year_suffix}",
        branch_code=branch_code,
        branch_name=branch_name,
        college_code=college_code,
        serial_no=serial_no,
    )


async def check_beu_result_portal(reg_no: str) -> ResultPortalCheck:
    """Verify whether the official BEU results portal is currently online."""
    headers = {
        "User-Agent": "BEU-Insider-Bot/1.0 (+https://t.me/beuinsider)",
    }
    try:
        async with httpx.AsyncClient(
            timeout=httpx.Timeout(6.0, connect=4.0),
            follow_redirects=True,
        ) as client:
            response = await client.get(BEU_RESULTS_URL, headers=headers)
            is_up = response.status_code < 500
            detail = (
                "Official BEU Results portal is online and accepting lookups."
                if is_up
                else f"BEU Results server returned HTTP {response.status_code} (may be under heavy traffic)."
            )
            return ResultPortalCheck(
                portal_reachable=is_up,
                status_code=response.status_code,
                portal_url=BEU_RESULTS_URL,
                detail=detail,
            )
    except (httpx.TimeoutException, httpx.RequestError) as exc:
        logger.info("BEU result portal probe failed for %s: %s", reg_no, exc)
        return ResultPortalCheck(
            portal_reachable=False,
            status_code=None,
            portal_url=BEU_RESULTS_URL,
            detail=(
                "Could not reach results.beu-bih.ac.in right now "
                "(university servers often experience heavy traffic or maintenance)."
            ),
        )


def build_start_keyboard() -> InlineKeyboardMarkup:
    """Build the main /start inline keyboard menu."""
    keyboard = [
        [
            InlineKeyboardButton("📚 Syllabus", callback_data="menu:syllabus"),
            InlineKeyboardButton("📝 PYQs", callback_data="menu:pyqs"),
        ],
        [
            InlineKeyboardButton("📖 Notes", callback_data="menu:notes"),
            InlineKeyboardButton("🎓 BEU Results", callback_data="menu:results"),
        ],
        [
            InlineKeyboardButton(
                "📢 Join BEU Insider Channel", url=OFFICIAL_CHANNEL_URL
            ),
        ],
    ]
    return InlineKeyboardMarkup(keyboard)


def build_resources_keyboard() -> InlineKeyboardMarkup:
    """Build branch-wise resource navigation buttons."""
    keyboard = [
        [
            InlineKeyboardButton("💻 CSE / IT", callback_data="res:cse"),
            InlineKeyboardButton("📡 ECE", callback_data="res:ece"),
        ],
        [
            InlineKeyboardButton("⚡ EE / EEE", callback_data="res:ee"),
            InlineKeyboardButton("⚙️ ME", callback_data="res:me"),
        ],
        [
            InlineKeyboardButton("🏗️ Civil (CE)", callback_data="res:ce"),
            InlineKeyboardButton("🧪 1st Year Common", callback_data="res:fy"),
        ],
        [
            InlineKeyboardButton("🌐 Official BEU Portal", url=BEU_MAIN_URL),
            InlineKeyboardButton("📢 BEU Insider", url=OFFICIAL_CHANNEL_URL),
        ],
    ]
    return InlineKeyboardMarkup(keyboard)


def build_result_keyboard() -> InlineKeyboardMarkup:
    """Build inline links for checking BEU semester results."""
    return InlineKeyboardMarkup(
        [
            [
                InlineKeyboardButton(
                    "🎓 Open BEU Results Portal", url=BEU_RESULTS_URL
                )
            ],
            [
                InlineKeyboardButton("🌐 BEU Official Website", url=BEU_MAIN_URL),
                InlineKeyboardButton(
                    "📢 Result Updates", url=OFFICIAL_CHANNEL_URL
                ),
            ],
        ]
    )


def build_back_to_menu_keyboard() -> InlineKeyboardMarkup:
    """Keyboard shown on sub-views to return to /start or open channel."""
    return InlineKeyboardMarkup(
        [
            [
                InlineKeyboardButton("⬅️ Main Menu", callback_data="menu:home"),
                InlineKeyboardButton("📢 BEU Insider", url=OFFICIAL_CHANNEL_URL),
            ]
        ]
    )


BRANCH_RESOURCE_DETAILS: dict[str, str] = {
    "cse": (
        "💻 <b>CSE / IT Resources (BEU B.Tech)</b>\n\n"
        "• <b>Core Subjects:</b> Data Structures & Algorithms, DBMS, OS, Computer Networks, COA, OOPs (Java/C++), Software Engineering, Compiler Design.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"Give me BEU 4th sem OS important PYQ topics in Hinglish\"</i>"
    ),
    "ece": (
        "📡 <b>ECE Resources (BEU B.Tech)</b>\n\n"
        "• <b>Core Subjects:</b> Analog Electronics, Digital Logic Design, Signals & Systems, Electromagnetic Waves, Microprocessors (8085/8086), Control Systems, VLSI.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"Explain Karnaugh Map minimization with PYQ example\"</i>"
    ),
    "ee": (
        "⚡ <b>EE / EEE Resources (BEU B.Tech)</b>\n\n"
        "• <b>Core Subjects:</b> Network Theory, Electrical Machines I & II, Power Systems, Power Electronics, Control Systems, Measurements & Instrumentation.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"Transformer efficiency aur losses ke short notes do\"</i>"
    ),
    "me": (
        "⚙️ <b>Mechanical Engineering Resources (BEU B.Tech)</b>\n\n"
        "• <b>Core Subjects:</b> Engineering Thermodynamics, Fluid Mechanics, Strength of Materials (SOM), Theory of Machines, Heat Transfer, Manufacturing Technology.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"Carnot cycle vs Rankine cycle exam points\"</i>"
    ),
    "ce": (
        "🏗️ <b>Civil Engineering Resources (BEU B.Tech)</b>\n\n"
        "• <b>Core Subjects:</b> Structural Analysis, Geotechnical Engineering, Concrete Technology, Surveying, Fluid Mechanics, Transportation & Environmental Engineering.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"Shear force and bending moment diagram rules\"</i>"
    ),
    "fy": (
        "🧪 <b>1st Year Common (Physics & Chemistry Groups)</b>\n\n"
        "• <b>Core Subjects:</b> Engineering Mathematics I & II, Engineering Physics, Engineering Chemistry, PPS (C Programming), BEE, Engineering Graphics & Design, Workshop.\n"
        f"• <b>Official Syllabus:</b> {BEU_SYLLABUS_URL}\n"
        f"• <b>Notes & PYQs Channel:</b> {OFFICIAL_CHANNEL_URL}\n\n"
        "💡 <i>Ask me directly! Example: \"BEU 1st sem Engineering Maths matrices important questions\"</i>"
    ),
}


MENU_SECTION_TEXTS: dict[str, str] = {
    "syllabus": (
        "📚 <b>BEU B.Tech Syllabus</b>\n\n"
        f"• Official BEU Syllabus Portal: {BEU_SYLLABUS_URL}\n"
        f"• Branch-wise Syllabus PDFs: {OFFICIAL_CHANNEL_URL}\n\n"
        "💬 <b>Pro Tip:</b> Send me your branch and semester (e.g., <i>\"BEU CSE 5th sem DBMS syllabus\"</i>) "
        "and I will break down the module-wise syllabus right here!"
    ),
    "pyqs": (
        "📝 <b>BEU Previous Year Questions (PYQs)</b>\n\n"
        f"• Download Semester-wise PYQ PDFs: {OFFICIAL_CHANNEL_URL}\n"
        "• Use /resources to pick your branch.\n\n"
        "💬 <b>Pro Tip:</b> Ask me for high-weightage PYQs or solutions for any subject "
        "(e.g., <i>\"BEU 3rd sem DSA most repeated questions\"</i>)."
    ),
    "notes": (
        "📖 <b>Exam-Oriented BEU Notes</b>\n\n"
        f"• Curated Handwritten & Unit Notes: {OFFICIAL_CHANNEL_URL}\n"
        "• Use /resources for branch-wise quick links.\n\n"
        "💬 <b>Pro Tip:</b> Ask any topic in English, Hindi, or Hinglish "
        "(e.g., <i>\"Deadlock kya hota hai? Short exam notes do\"</i>)."
    ),
    "results": (
        "🎓 <b>BEU Semester Results</b>\n\n"
        f"• Official Results Portal: {BEU_RESULTS_URL}\n"
        f"• University Portal: {BEU_MAIN_URL}\n\n"
        "To check your registration details & result link directly, send:\n"
        "<code>/result &lt;11-digit_reg_no&gt;</code>\n"
        "Example: <code>/result 22105128001</code>"
    ),
}
