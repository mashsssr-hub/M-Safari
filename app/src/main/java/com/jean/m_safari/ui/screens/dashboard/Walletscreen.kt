package com.jean.m_safari.ui.screens.dashboard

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

// ── Theme colors ──
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)

// ── Gradient ──
private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val accentGradient = Brush.linearGradient(
    colors = listOf(BrandTeal, BrandTealLight)
)

@Composable
fun WalletScreen(navController: NavHostController) {

    var tokens by remember { mutableStateOf(12) }
    var showSponsorDialog by remember { mutableStateOf(false) }
    var showBusCodeDialog by remember { mutableStateOf(false) }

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

            Text(
                "Wallet",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            // ── Balance Card ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentGradient, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Your Tokens", color = BrandDark)
                    Text(
                        "$tokens",
                        color = BrandDark,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Actions ──
            ActionRow(
                "Top Up",
                Icons.Default.Add,
                onClick = { tokens += 5 } // simulate
            )

            ActionRow(
                "Top Up (Loan)",
                Icons.Default.CreditCard,
                onClick = { tokens += 3 } // simulate loan
            )

            ActionRow(
                "Pay via QR",
                Icons.Default.QrCodeScanner,
                onClick = {
                    // navigate to scanner screen later
                }
            )

            ActionRow(
                "Enter Bus Code",
                Icons.Default.Keyboard,
                onClick = { showBusCodeDialog = true }
            )

            ActionRow(
                "Sponsor a Ride",
                Icons.Default.VolunteerActivism,
                onClick = { showSponsorDialog = true }
            )
        }

        // ── Sponsor Dialog ──
        if (showSponsorDialog) {
            var amount by remember { mutableStateOf("") }
            var recipient by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showSponsorDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        val amt = amount.toIntOrNull() ?: 0
                        if (amt <= tokens) tokens -= amt
                        showSponsorDialog = false
                    }) {
                        Text("Send", color = BrandTeal)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSponsorDialog = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Sponsor Tokens") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = recipient,
                            onValueChange = { recipient = it },
                            label = { Text("Recipient Phone") }
                        )
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("Amount") }
                        )
                    }
                }
            )
        }

        // ── Bus Code Dialog ──
        if (showBusCodeDialog) {
            var code by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showBusCodeDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        tokens -= 1 // simulate fare
                        showBusCodeDialog = false
                    }) {
                        Text("Pay", color = BrandTeal)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBusCodeDialog = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Enter Bus Code") },
                text = {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Bus Code") }
                    )
                }
            )
        }
    }
}

// ── Reusable Action Row ──
@Composable
fun ActionRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(Color(0xFF121F3D), RoundedCornerShape(16.dp))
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
fun WalletScreenPreview() {
    WalletScreen(navController = rememberNavController())
}
