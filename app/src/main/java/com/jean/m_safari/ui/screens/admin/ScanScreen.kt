package com.jean.m_safari.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)
private val FieldBorder     = Color(0xFF243358)
private val ErrorRed        = Color(0xFFFF4D6D)
private val SuccessGreen    = Color(0xFF00C9A7)

// ── Background ────────────────────────────────────────────────────────────────
private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val tealGradient = Brush.linearGradient(
    colors = listOf(BrandTeal, BrandTealLight)
)

// ── Scan states ───────────────────────────────────────────────────────────────
sealed class ScanState {
    object Idle : ScanState()
    object Scanning : ScanState()
    data class Success(
        val code: String,
        val info: String
    ) : ScanState()

    data class Error(
        val message: String
    ) : ScanState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    navController: NavHostController
) {

    // ── States ────────────────────────────────────────────────────────────────
    var torchOn by remember { mutableStateOf(false) }

    var scanState by remember {
        mutableStateOf<ScanState>(ScanState.Scanning)
    }

    // ── Animations ────────────────────────────────────────────────────────────
    val infiniteTransition =
        rememberInfiniteTransition(label = "scanner")

    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // ── Auto navigate on success ─────────────────────────────────────────────
    LaunchedEffect(scanState) {

        if (scanState is ScanState.Success) {

            delay(1200)

            val code =
                (scanState as ScanState.Success).code

            navController.navigate(
                "confirmation_screen/$code"
            )
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        // Decorative glow
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-80).dp, y = (-80).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BrandTeal.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(20.dp))

            // ── TOP BAR ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Scan QR Code",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        text = "Bus Token Verification",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = {
                        torchOn = !torchOn
                    }
                ) {

                    Icon(
                        imageVector =
                            if (torchOn)
                                Icons.Default.FlashOn
                            else
                                Icons.Default.FlashOff,

                        contentDescription = null,

                        tint =
                            if (torchOn)
                                BrandTeal
                            else
                                TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(50.dp))

            // ── SCANNER FRAME ────────────────────────────────────────────────
            val frameSize = 290.dp

            Box(
                modifier = Modifier.size(frameSize),
                contentAlignment = Alignment.Center
            ) {

                // Camera placeholder
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF050A12))
                        .border(
                            width = 1.dp,
                            color = FieldBorder,
                            shape = RoundedCornerShape(28.dp)
                        )
                )

                // QR Icon
                if (scanState is ScanState.Scanning) {

                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.06f),
                        modifier = Modifier.size(120.dp)
                    )
                }

                // ── Scan line ────────────────────────────────────────────────
                if (scanState is ScanState.Scanning) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 26.dp)
                            .height(3.dp)
                            .offset(
                                y = (
                                        (frameSize.value * scanLineY)
                                                - (frameSize.value / 2)
                                        ).dp
                            )
                            .background(
                                brush = tealGradient,
                                shape = RoundedCornerShape(50.dp)
                            )
                    )
                }

                // ── Success Overlay ──────────────────────────────────────────
                this@Column.AnimatedVisibility(
                    visible = scanState is ScanState.Success,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                SuccessGreen.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(90.dp)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "Valid Token",
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }
                }

                // ── Error Overlay ────────────────────────────────────────────
                this@Column.AnimatedVisibility(
                    visible = scanState is ScanState.Error,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                ErrorRed.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(90.dp)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "Invalid Token",
                                color = ErrorRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }
                }

                // ── Scanner corners ──────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {

                            val strokeWidth = 5.dp.toPx()
                            val cornerLen = 40.dp.toPx()
                            val pad = 12.dp.toPx()

                            val color =
                                BrandTeal.copy(alpha = glowAlpha)

                            // TOP LEFT
                            drawLine(
                                color,
                                Offset(pad, pad),
                                Offset(pad + cornerLen, pad),
                                strokeWidth
                            )

                            drawLine(
                                color,
                                Offset(pad, pad),
                                Offset(pad, pad + cornerLen),
                                strokeWidth
                            )

                            // TOP RIGHT
                            drawLine(
                                color,
                                Offset(size.width - pad, pad),
                                Offset(size.width - pad - cornerLen, pad),
                                strokeWidth
                            )

                            drawLine(
                                color,
                                Offset(size.width - pad, pad),
                                Offset(size.width - pad, pad + cornerLen),
                                strokeWidth
                            )

                            // BOTTOM LEFT
                            drawLine(
                                color,
                                Offset(pad, size.height - pad),
                                Offset(pad + cornerLen, size.height - pad),
                                strokeWidth
                            )

                            drawLine(
                                color,
                                Offset(pad, size.height - pad),
                                Offset(pad, size.height - pad - cornerLen),
                                strokeWidth
                            )

                            // BOTTOM RIGHT
                            drawLine(
                                color,
                                Offset(size.width - pad, size.height - pad),
                                Offset(
                                    size.width - pad - cornerLen,
                                    size.height - pad
                                ),
                                strokeWidth
                            )

                            drawLine(
                                color,
                                Offset(size.width - pad, size.height - pad),
                                Offset(
                                    size.width - pad,
                                    size.height - pad - cornerLen
                                ),
                                strokeWidth
                            )
                        }
                )
            }

            Spacer(Modifier.height(30.dp))

            // ── Status text ──────────────────────────────────────────────────
            Text(
                text =
                    when (scanState) {

                        is ScanState.Scanning ->
                            "Align QR code inside frame"

                        is ScanState.Success ->
                            "Token verified successfully"

                        is ScanState.Error ->
                            "Invalid QR code"

                        else -> ""
                    },

                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(40.dp))

            // ── Simulate Scan Button ─────────────────────────────────────────
            Button(
                onClick = {

                    // Replace later with REAL scanner result
                    scanState = ScanState.Success(
                        code = "CODE123456",
                        info = "Bus Route A"
                    )
                },

                shape = RoundedCornerShape(18.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),

                contentPadding = PaddingValues(0.dp),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = tealGradient,
                            shape = RoundedCornerShape(18.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = BrandDark
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "Simulate Scan",
                            color = BrandDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // ── Fake invalid button for testing ──────────────────────────────
            Text(
                text = "Test Invalid QR",
                color = ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.clickable {

                    scanState =
                        ScanState.Error("Invalid token")
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScanScreenPreview() {
    ScanScreen(
        navController = rememberNavController()
    )
}