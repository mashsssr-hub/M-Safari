package com.jean.m_safari.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.navigation.ROUT_ADD_OPERATOR
import com.jean.m_safari.navigation.ROUT_PROMOTE
import com.jean.m_safari.navigation.ROUT_VIEW_OPERATORS

// ───────────────── COLORS ─────────────────
private val BrandTeal      = Color(0xFF00C9A7)
private val BrandTealLight = Color(0xFF4DFFD8)
private val BrandDark      = Color(0xFF0A0E1A)
private val BrandMid       = Color(0xFF0F1729)
private val BrandCard      = Color(0xFF121F3D)
private val TextPrimary    = Color(0xFFF0F4FF)
private val TextSecondary  = Color(0xFF8A96B0)

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val accentGradient = Brush.linearGradient(
    colors = listOf(BrandTeal, BrandTealLight)
)

@Composable
fun SuperAdminDashboard(
    navController: NavHostController
) {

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

            Spacer(Modifier.height(20.dp))

            // ───────────────── HEADER ─────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(accentGradient),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.SupervisorAccount,
                        contentDescription = null,
                        tint = BrandDark,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column {

                    Text(
                        text = "Super Admin",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Manage operators, users & admins",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // ───────────────── STATS ─────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DashboardCard(
                    title = "Operators",
                    value = "24",
                    icon = Icons.Default.DirectionsBus,
                    modifier = Modifier.weight(1f)
                )

                DashboardCard(
                    title = "Admins",
                    value = "8",
                    icon = Icons.Default.AdminPanelSettings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            DashboardCard(
                title = "Total Users",
                value = "132",
                icon = Icons.Default.Group,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(30.dp))

            // ───────────────── QUICK ACTIONS ─────────────────
            Text(
                text = "Quick Actions",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                item {

                    ActionCard(
                        title = "View Operators",
                        subtitle = "See all registered operators",
                        icon = Icons.Default.Group,
                        onClick = {
                            navController.navigate(ROUT_VIEW_OPERATORS)
                        }
                    )
                }

                item {

                    ActionCard(
                        title = "Add Operator",
                        subtitle = "Register a new bus operator",
                        icon = Icons.Default.PersonAdd,
                        onClick = {
                            navController.navigate(ROUT_ADD_OPERATOR)
                        }
                    )
                }

                item {

                    ActionCard(
                        title = "Promote Users",
                        subtitle = "Promote users to admin",
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = {
                            navController.navigate(ROUT_PROMOTE)
                        }
                    )
                }

                item {
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
    }
}

// ───────────────── ACTION CARD ─────────────────
@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandCard
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        BrandTeal.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    icon,
                    contentDescription = null,
                    tint = BrandTeal
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

// ───────────────── DASHBOARD CARD ─────────────────
@Composable
fun DashboardCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandCard
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandTeal.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    icon,
                    contentDescription = null,
                    tint = BrandTeal
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = value,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = title,
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminDashboardPreview() {

    SuperAdminDashboard(
        navController = rememberNavController()
    )
}