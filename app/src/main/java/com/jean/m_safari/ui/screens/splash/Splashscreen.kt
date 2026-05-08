package com.jean.m_safari.ui.screens.splash

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.AuthViewModel
import kotlinx.coroutines.delay

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal        = Color(0xFF00C9A7)
private val BrandTealLight   = Color(0xFF4DFFD8)
private val BrandDark        = Color(0xFF0A0E1A)
private val BrandMid         = Color(0xFF0F1729)
private val BrandCard        = Color(0xFF121F3D)
private val TextPrimary      = Color(0xFFF0F4FF)
private val TextSecondary    = Color(0xFF8A96B0)
private val SubtleAccent     = Color(0xFF1A2E50)

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val busIconGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00C9A7), Color(0xFF0077FF))
)

// ── Splash screen ──────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = remember { AuthViewModel() }

    // ── Animation states ──
    var logoVisible      by remember { mutableStateOf(false) }
    var wordmarkVisible  by remember { mutableStateOf(false) }
    var taglineVisible   by remember { mutableStateOf(false) }
    var dotsVisible      by remember { mutableStateOf(false) }
    var roadVisible      by remember { mutableStateOf(false) }

    // ── Logo pulse + scale ──
    val logoScale by animateFloatAsState(
        targetValue   = if (logoVisible) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "logoScale"
    )

    // ── Continuous bus bob ──
    val busOffset by animateFloatAsState(
        targetValue   = if (logoVisible) 0f else -6f,
        animationSpec = infiniteRepeatable(
            animation  = tween(900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "busOffset"
    )

    // ── Road dash progress ──
    val roadProgress by animateFloatAsState(
        targetValue   = if (roadVisible) 1f else 0f,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "roadProgress"
    )

    // ── Dot pulse ──
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(600),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ), label = "d1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(600),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(200)
        ), label = "d2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(600),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(400)
        ), label = "d3"
    )

    // ── Splash sequence then route ──
    LaunchedEffect(Unit) {
        delay(100);  logoVisible     = true
        delay(400);  wordmarkVisible = true
        delay(300);  taglineVisible  = true
        delay(200);  roadVisible     = true
        delay(300);  dotsVisible     = true
        delay(1800)  // hold splash

        // Route based on session
        val isLoggedIn = authViewModel.isLoggedIn()
        if (isLoggedIn) {
            navController.navigate("dashboard") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier          = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient),
        contentAlignment  = Alignment.Center
    ) {
        // Top-left radial blob
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.TopStart)
                .offset(x = (-100).dp, y = (-100).dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(BrandTeal.copy(alpha = 0.10f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        // Bottom-right radial blob
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 80.dp, y = 80.dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF0077FF).copy(alpha = 0.10f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        // ── Road line at bottom ──
        Box(
            modifier = Modifier
                .fillMaxWidth(roadProgress)
                .height(3.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, BrandTeal.copy(alpha = 0.6f), Color.Transparent)
                    )
                )
        )

        // ── Center content ──
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Bus icon badge with bob animation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(logoScale)
                    .offset(y = busOffset.dp)
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(brush = busIconGradient)
            ) {
                Icon(
                    imageVector        = Icons.Default.DirectionsBus,
                    contentDescription = "M-Safiri Bus",
                    tint               = Color.White,
                    modifier           = Modifier.size(48.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            // Wordmark
            AnimatedVisibility(
                visible = wordmarkVisible,
                enter   = fadeIn(tween(500)) + slideInVertically(
                    animationSpec  = tween(500),
                    initialOffsetY = { 30 }
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text          = "m",
                        fontSize      = 36.sp,
                        fontWeight    = FontWeight.Black,
                        color         = BrandTeal,
                        letterSpacing = (-1.5).sp
                    )
                    Text(
                        text          = "-safiri",
                        fontSize      = 36.sp,
                        fontWeight    = FontWeight.Black,
                        color         = TextPrimary,
                        letterSpacing = (-1.5).sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Tagline pill
            AnimatedVisibility(
                visible = taglineVisible,
                enter   = fadeIn(tween(500)) + slideInVertically(
                    animationSpec  = tween(500),
                    initialOffsetY = { 20 }
                )
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(SubtleAccent)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text          = "🚌  Smart Bus Tokens",
                        fontSize      = 12.sp,
                        color         = BrandTeal,
                        fontWeight    = FontWeight.Medium,
                        letterSpacing = 0.4.sp
                    )
                }
            }

            Spacer(Modifier.height(60.dp))

            // Loading dots
            AnimatedVisibility(
                visible = dotsVisible,
                enter   = fadeIn(tween(400))
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dot1Alpha)
                            .clip(CircleShape)
                            .background(BrandTeal)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dot2Alpha)
                            .clip(CircleShape)
                            .background(BrandTeal)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dot3Alpha)
                            .clip(CircleShape)
                            .background(BrandTeal)
                    )
                }
            }
        }

        // ── Version tag at bottom ──
        AnimatedVisibility(
            visible = taglineVisible,
            enter   = fadeIn(tween(800)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text      = "v1.0.0",
                fontSize  = 11.sp,
                color     = TextSecondary.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun SplashScreenPreview() {
    SplashScreen(rememberNavController())
}