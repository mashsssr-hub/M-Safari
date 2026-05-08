package com.jean.m_safari.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
fun AdminScreen(navController: NavHostController) {

    // ── Simulated data ──
    var totalTokens by remember { mutableIntStateOf(128) }
    var totalCash by remember { mutableIntStateOf(6400) } // KES
    var tripsToday by remember { mutableIntStateOf(18) }

    var showPayoutDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // ── Header ──
            Text(
                "Conductor Panel",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            // ── Earnings Card ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentGradient, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Total Earnings", color = BrandDark)
                    Text(
                        "KES $totalCash",
                        color = BrandDark,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "$totalTokens tokens collected",
                        color = BrandDark,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Stats Row ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                StatCard("Trips", tripsToday.toString())
                StatCard("Tokens", totalTokens.toString())
            }

            Spacer(Modifier.height(20.dp))

            // ── Actions ──
            AdminAction(
                "Scan Passenger QR",
                Icons.Default.QrCodeScanner
            ) {
                navController.navigate("qr_scanner")
            }

            AdminAction(
                "Manual Ticket Entry",
                Icons.Default.Keyboard
            ) {
                navController.navigate("manual_entry")
            }

            AdminAction(
                "Convert Tokens to Cash",
                Icons.Default.AttachMoney
            ) {
                showPayoutDialog = true
            }
        }

        // ── Payout Dialog ──
        if (showPayoutDialog) {
            var amount by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showPayoutDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        val amt = amount.toIntOrNull() ?: 0
                        if (amt <= totalCash) {
                            totalCash -= amt
                            totalTokens = 0
                        }
                        showPayoutDialog = false
                    }) {
                        Text("Withdraw", color = BrandTeal)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPayoutDialog = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Withdraw Earnings") },
                text = {
                    Column {
                        Text("Send to registered phone number")
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("Amount (KES)") }
                        )
                    }
                }
            )
        }
    }
}

// ── Stat Card ──
@Composable
fun RowScope.StatCard(title: String, value: String) {
    Box(
        modifier = Modifier
            .weight(1f)
            .background(BrandCard, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(title, color = TextSecondary, fontSize = 12.sp)
            Text(value, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

// ── Action Row ──
@Composable
fun AdminAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(BrandCard, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0xFF1A2E50), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BrandTeal)
        }

        Spacer(Modifier.width(12.dp))

        Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun AdminScreenPreview() {
    AdminScreen(navController = rememberNavController())
}
