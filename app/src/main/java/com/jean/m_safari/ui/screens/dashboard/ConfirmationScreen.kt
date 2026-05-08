package com.jean.m_safari.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

private val BrandTeal = Color(0xFF00C9A7)
private val BrandDark = Color(0xFF0A0E1A)
private val BrandMid = Color(0xFF0F1729)
private val BrandCard = Color(0xFF121F3D)

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard)
)

@Composable
fun ConfirmationScreen(
    navController: NavHostController,
    code: String?
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF121F3D)
            ),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = BrandTeal,
                    modifier = Modifier.size(90.dp)
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Token Verified",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "QR Code scanned successfully.",
                    color = Color.LightGray
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Token Code",
                    color = BrandTeal
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = code ?: "N/A",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Text("Done")
                }
            }
        }
    }
}
@Composable
@Preview(showBackground = true)
fun ConfirmationScreenPreview() {
    val code = null
    ConfirmationScreen(rememberNavController(), code)
}