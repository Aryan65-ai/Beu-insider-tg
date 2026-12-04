package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NewBadgeRed
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.viewmodel.AppRoute

/**
 * Custom vector graduation cap + open book crest matching the BEU Insider Splash & Login screens.
 */
@Composable
fun BeuCrestLogo(
    color: Color = Color.White,
    accentColor: Color = AmberGold,
    size: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Graduation cap diamond top
        val capPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.88f, h * 0.25f)
            lineTo(w * 0.50f, h * 0.41f)
            lineTo(w * 0.12f, h * 0.25f)
            close()
        }
        drawPath(capPath, color = color)

        // Cap base crown
        val crownPath = Path().apply {
            moveTo(w * 0.27f, h * 0.34f)
            lineTo(w * 0.27f, h * 0.51f)
            quadraticTo(w * 0.50f, h * 0.60f, w * 0.73f, h * 0.51f)
            lineTo(w * 0.73f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.44f)
            close()
        }
        drawPath(crownPath, color = color)

        // Tassel hanging on the right
        drawLine(
            color = color,
            start = Offset(w * 0.80f, h * 0.28f),
            end = Offset(w * 0.80f, h * 0.49f),
            strokeWidth = w * 0.032f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = accentColor,
            radius = w * 0.042f,
            center = Offset(w * 0.80f, h * 0.51f)
        )

        // Open book pages (left & right curving upward toward spine)
        val leftBook = Path().apply {
            moveTo(w * 0.12f, h * 0.62f)
            quadraticTo(w * 0.31f, h * 0.57f, w * 0.48f, h * 0.72f)
            lineTo(w * 0.48f, h * 0.87f)
            quadraticTo(w * 0.30f, h * 0.74f, w * 0.12f, h * 0.78f)
            close()
        }
        val rightBook = Path().apply {
            moveTo(w * 0.88f, h * 0.62f)
            quadraticTo(w * 0.69f, h * 0.57f, w * 0.52f, h * 0.72f)
            lineTo(w * 0.52f, h * 0.87f)
            quadraticTo(w * 0.70f, h * 0.74f, w * 0.88f, h * 0.78f)
            close()
        }
        drawPath(leftBook, color = color)
        drawPath(rightBook, color = color)

        // Bottom book cover cradle stroke
        val cradle = Path().apply {
            moveTo(w * 0.08f, h * 0.83f)
            quadraticTo(w * 0.28f, h * 0.79f, w * 0.50f, h * 0.92f)
            quadraticTo(w * 0.72f, h * 0.79f, w * 0.92f, h * 0.83f)
        }
        drawPath(
            path = cradle,
            color = color,
            style = Stroke(width = w * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun BeuBrandWordmark(
    beuColor: Color = Color.White,
    insiderColor: Color = AmberGold,
    fontSize: TextUnit = 32.sp,
    stacked: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (stacked) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BEU",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = fontSize,
                letterSpacing = 1.sp,
                color = beuColor,
                lineHeight = fontSize
            )
            Text(
                text = "INSIDER",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = fontSize,
                letterSpacing = 1.sp,
                color = insiderColor,
                lineHeight = fontSize
            )
        }
    } else {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = beuColor, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                    append("BEU ")
                }
                withStyle(SpanStyle(color = insiderColor, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                    append("INSIDER")
                }
            },
            fontFamily = OutfitFontFamily,
            fontSize = fontSize,
            letterSpacing = 0.8.sp,
            modifier = modifier
        )
    }
}

/**
 * Friendly vector student avatar giving a thumbs-up, matching the Home Dashboard & Profile screens.
 */
@Composable
fun StudentAvatarIllustration(
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = Color(0xFFD6E8FF)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Shoulders / Blue hoodie
            val shirtPath = Path().apply {
                moveTo(w * 0.14f, h * 1.0f)
                quadraticTo(w * 0.22f, h * 0.68f, w * 0.50f, h * 0.68f)
                quadraticTo(w * 0.78f, h * 0.68f, w * 0.86f, h * 1.0f)
                close()
            }
            drawPath(shirtPath, color = Color(0xFF1E48A8))

            // Hoodie collar V-neck
            val collarPath = Path().apply {
                moveTo(w * 0.38f, h * 0.70f)
                lineTo(w * 0.50f, h * 0.86f)
                lineTo(w * 0.62f, h * 0.70f)
                close()
            }
            drawPath(collarPath, color = Color(0xFFF3F4F6))

            // Neck
            drawRoundRect(
                color = Color(0xFFF0C09B),
                topLeft = Offset(w * 0.43f, h * 0.58f),
                size = Size(w * 0.14f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.04f)
            )

            // Face
            drawOval(
                color = Color(0xFFFAD1B0),
                topLeft = Offset(w * 0.30f, h * 0.22f),
                size = Size(w * 0.40f, h * 0.42f)
            )

            // Ears
            drawCircle(color = Color(0xFFF0C09B), radius = w * 0.055f, center = Offset(w * 0.30f, h * 0.44f))
            drawCircle(color = Color(0xFFF0C09B), radius = w * 0.055f, center = Offset(w * 0.70f, h * 0.44f))

            // Hair
            val hairPath = Path().apply {
                moveTo(w * 0.28f, h * 0.41f)
                quadraticTo(w * 0.27f, h * 0.15f, w * 0.51f, h * 0.15f)
                quadraticTo(w * 0.74f, h * 0.15f, w * 0.72f, h * 0.41f)
                quadraticTo(w * 0.66f, h * 0.29f, w * 0.54f, h * 0.30f)
                quadraticTo(w * 0.38f, h * 0.28f, w * 0.28f, h * 0.41f)
                close()
            }
            drawPath(hairPath, color = Color(0xFF1F2430))

            // Eyes & Brows
            drawCircle(color = Color(0xFF1F2430), radius = w * 0.026f, center = Offset(w * 0.42f, h * 0.42f))
            drawCircle(color = Color(0xFF1F2430), radius = w * 0.026f, center = Offset(w * 0.58f, h * 0.42f))
            drawLine(
                color = Color(0xFF1F2430),
                start = Offset(w * 0.38f, h * 0.36f),
                end = Offset(w * 0.46f, h * 0.35f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF1F2430),
                start = Offset(w * 0.54f, h * 0.35f),
                end = Offset(w * 0.62f, h * 0.36f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )

            // Smile
            val smile = Path().apply {
                moveTo(w * 0.43f, h * 0.51f)
                quadraticTo(w * 0.50f, h * 0.58f, w * 0.57f, h * 0.51f)
            }
            drawPath(
                path = smile,
                color = Color(0xFF9C4B38),
                style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
            )

            // Thumbs up hand on bottom right
            drawRoundRect(
                color = Color(0xFFFAD1B0),
                topLeft = Offset(w * 0.72f, h * 0.66f),
                size = Size(w * 0.14f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.05f)
            )
            drawRoundRect(
                color = Color(0xFFFAD1B0),
                topLeft = Offset(w * 0.75f, h * 0.56f),
                size = Size(w * 0.06f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
        }
    }
}

/**
 * Custom Red PDF Document Icon matching Notes & Downloads screens in the mockup.
 */
@Composable
fun PdfBadgeIcon(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Paper body with folded top-right corner
            val docPath = Path().apply {
                moveTo(w * 0.14f, h * 0.08f)
                lineTo(w * 0.68f, h * 0.08f)
                lineTo(w * 0.88f, h * 0.28f)
                lineTo(w * 0.88f, h * 0.92f)
                lineTo(w * 0.14f, h * 0.92f)
                close()
            }
            drawPath(docPath, color = ErrorRed)

            // Folded corner highlight
            val foldPath = Path().apply {
                moveTo(w * 0.68f, h * 0.08f)
                lineTo(w * 0.68f, h * 0.28f)
                lineTo(w * 0.88f, h * 0.28f)
                close()
            }
            drawPath(foldPath, color = Color(0xFFFFCDD2))

            // White inner strip for PDF text
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.20f, h * 0.45f),
                size = Size(w * 0.62f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.05f)
            )
        }
        Text(
            text = "PDF",
            fontSize = (size.value * 0.22f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = ErrorRed,
            modifier = Modifier.padding(top = size * 0.19f)
        )
    }
}

/**
 * Curved Royal Navy bottom wave accent used across screens in the mockup.
 */
@Composable
fun BeuBottomWave(
    height: Dp = 28.dp,
    includeGoldAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height

        if (includeGoldAccent) {
            val goldWave = Path().apply {
                moveTo(0f, h * 0.45f)
                quadraticTo(w * 0.35f, h * 0.05f, w * 0.72f, h * 0.50f)
                quadraticTo(w * 0.88f, h * 0.70f, w, h * 0.38f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(goldWave, color = AmberGold)
        }

        val navyWave = Path().apply {
            moveTo(0f, h * 0.55f)
            quadraticTo(w * 0.30f, h * 0.15f, w * 0.65f, h * 0.62f)
            quadraticTo(w * 0.85f, h * 0.88f, w, h * 0.45f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(navyWave, color = NavyPrimary)
    }
}

/**
 * Deep Navy Top AppBar matching the mockup screens.
 */
@Composable
fun BeuNavyTopBar(
    title: String? = null,
    showBack: Boolean = false,
    showMenu: Boolean = false,
    onLeftClick: () -> Unit,
    rightIcon: ImageVector? = null,
    rightBadgeCount: Int = 0,
    onRightClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = NavyPrimary,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showBack) {
                IconButton(
                    onClick = onLeftClick,
                    modifier = Modifier.testTag("top_bar_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            } else if (showMenu) {
                IconButton(
                    onClick = onLeftClick,
                    modifier = Modifier.testTag("top_bar_menu_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            if (title == null) {
                BeuBrandWordmark(fontSize = 20.sp)
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (rightIcon != null && onRightClick != null) {
                IconButton(
                    onClick = onRightClick,
                    modifier = Modifier.testTag("top_bar_right_btn")
                ) {
                    if (rightBadgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = NewBadgeRed) {
                                    Text("$rightBadgeCount", color = Color.White, fontSize = 9.sp)
                                }
                            }
                        ) {
                            Icon(rightIcon, contentDescription = "Action", tint = Color.White)
                        }
                    } else {
                        Icon(rightIcon, contentDescription = "Action", tint = Color.White)
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }
    }
}

/**
 * Two-option Segmented Pill Toggle ("Semester | Branch", "Branch | Year", "All Files | My Files").
 */
@Composable
fun BeuSegmentedToggle(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFE5EAF3)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isLeftSelected) RoyalBlue else Color.Transparent)
                    .clickable(onClick = onSelectLeft)
                    .testTag("segment_left_${leftLabel.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leftLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isLeftSelected) Color.White else Color(0xFF4B5563)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (!isLeftSelected) RoyalBlue else Color.Transparent)
                    .clickable(onClick = onSelectRight)
                    .testTag("segment_right_${rightLabel.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rightLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (!isLeftSelected) Color.White else Color(0xFF4B5563)
                )
            }
        }
    }
}

/**
 * Clean 3-tab bottom bar matching the mockup ("Home", "Search", "Profile").
 */
@Composable
fun BeuBottomNavigationBar(
    currentRoute: AppRoute,
    onSelectTab: (AppRoute) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTabItem(
                    label = "Home",
                    selected = currentRoute == AppRoute.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onSelectTab(AppRoute.HOME) },
                    testTag = "nav_home"
                )
                BottomNavTabItem(
                    label = "Search",
                    selected = currentRoute == AppRoute.SEARCH,
                    selectedIcon = Icons.Filled.Search,
                    unselectedIcon = Icons.Outlined.Search,
                    onClick = { onSelectTab(AppRoute.SEARCH) },
                    testTag = "nav_search"
                )
                BottomNavTabItem(
                    label = "Profile",
                    selected = currentRoute == AppRoute.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    onClick = { onSelectTab(AppRoute.PROFILE) },
                    testTag = "nav_profile"
                )
            }
            BeuBottomWave(height = 10.dp)
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val activeColor = RoyalBlue
    val inactiveColor = Color(0xFF374151)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) activeColor else inactiveColor
        )
    }
}
