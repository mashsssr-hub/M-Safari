package com.jean.m_safari.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.text.SimpleDateFormat
import java.util.*

// ── Theme ──
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandRed        = Color(0xFFFF4D6D)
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

// ── Model ──
data class Transaction(
    val id: String,
    val type: String, // "PAYMENT", "TOPUP", "SPONSOR"
    val amount: Int,
    val description: String,
    val timestamp: Long,
    val status: String // SUCCESS / FAILED
)

@Composable
fun HistoryScreen(navController: NavHostController) {

    var search by remember { mutableStateOf("") }

    // Mock data (replace with Firebase later)
    val transactions = listOf(
        Transaction("TX1234", "PAYMENT", 50, "CBD → Westlands", System.currentTimeMillis(), "SUCCESS"),
        Transaction("TX1235", "TOPUP", 200, "MPesa Top-up", System.currentTimeMillis(), "SUCCESS"),
        Transaction("TX1236", "SPONSOR", 30, "Sent to John", System.currentTimeMillis(), "SUCCESS"),
        Transaction("TX1237", "PAYMENT", 80, "CBD → Rongai", System.currentTimeMillis(), "FAILED")
    )

    val filtered = transactions.filter {
        it.description.contains(search, true) ||
                it.type.contains(search, true) ||
                it.id.contains(search, true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                "Transaction History",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            // ── Search ──
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search transactions...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrandCard,
                    unfocusedContainerColor = BrandCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(Modifier.height(16.dp))

            // ── List ──
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                items(filtered, key = { it.id }) { tx ->
                    TransactionCard(tx)
                }
            }
        }
    }
}

// ── Transaction Card ──
@Composable
fun TransactionCard(tx: Transaction) {

    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    val icon = when (tx.type) {
        "PAYMENT" -> Icons.Default.DirectionsBus
        "TOPUP" -> Icons.Default.AddCircle
        "SPONSOR" -> Icons.Default.Favorite
        else -> Icons.Default.Receipt
    }

    val color = when (tx.type) {
        "PAYMENT" -> BrandTeal
        "TOPUP" -> Color(0xFF4DFFD8)
        "SPONSOR" -> Color(0xFFFFC107)
        else -> TextSecondary
    }

    val amountPrefix = if (tx.type == "TOPUP" || tx.type == "SPONSOR") "+" else "-"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BrandCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(icon, contentDescription = null, tint = color)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    tx.description,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    dateFormat.format(Date(tx.timestamp)),
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                Text(
                    "ID: ${tx.id}",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {

                Text(
                    "$amountPrefix KES ${tx.amount}",
                    color = color,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    tx.status,
                    color = if (tx.status == "SUCCESS") BrandTeal else BrandRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}