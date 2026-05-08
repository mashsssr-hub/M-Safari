package com.jean.m_safari.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

// ── Theme ──
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)

private val backgroundGradient = Brush.linearGradient(
    listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val accentGradient = Brush.linearGradient(
    listOf(BrandTeal, BrandTealLight)
)

@Composable
fun PaymentScreen(
    navController: NavHostController,
    busName: String = "Super Metro",
    route: String = "CBD → Westlands",
    fare: Int = 50,
    userBalance: Int = 120
) {

    var processing by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Header ──
            Text(
                "Confirm Payment",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            // ── Payment Card ──
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BrandCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.DirectionsBus,
                            contentDescription = null,
                            tint = BrandTeal
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(busName, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(route, color = TextSecondary, fontSize = 13.sp)

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(color = TextSecondary.copy(alpha = 0.2f))

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Fare", color = TextSecondary)
                        Text("KES $fare", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Balance", color = TextSecondary)
                        Text("KES $userBalance", color = TextPrimary)
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("After Payment", color = TextSecondary)
                        Text(
                            "KES ${userBalance - fare}",
                            color = if (userBalance >= fare) BrandTeal else Color.Red
                        )
                    }
                }
            }

            Spacer(Modifier.height(30.dp))

            // ── Pay Button ──
            Button(
                onClick = {
                    if (userBalance >= fare) {
                        processing = true

                        // simulate payment delay
                        processing = false
                        success = true
                    }
                },
                enabled = userBalance >= fare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
            ) {
                Text(
                    if (processing) "Processing..." else "Pay Now",
                    color = BrandDark,
                    fontWeight = FontWeight.Bold
                )
            }

            if (userBalance < fare) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Insufficient balance",
                    color = Color.Red,
                    fontSize = 12.sp
                )
            }
        }

        // ── Success Overlay ──
        if (success) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = BrandTeal,
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Payment Successful",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            navController.popBackStack("dashboard", false)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
                    ) {
                        Text("Done", color = BrandDark)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentScreenPreview() {
    PaymentScreen(navController = rememberNavController())
}
