package com.jean.m_safari.ui.screens.dashboard

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val CardBgAlt       = Color(0xFF0E1F3A)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)
private val SubtleAccent    = Color(0xFF1A2E50)
private val LoanAmber       = Color(0xFFFFB830)
private val LoanAmberLight  = Color(0xFFFFD580)
private val ErrorRed        = Color(0xFFFF4D6D)
private val NavBg           = Color(0xFF0C1525)

// ── Gradients ──────────────────────────────────────────────────────────────────
private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)
private val tealGradient  = Brush.linearGradient(listOf(BrandTeal, BrandTealLight))
private val loanGradient  = Brush.linearGradient(listOf(LoanAmber, LoanAmberLight))
private val balanceGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00897B), Color(0xFF0077C2)),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

// ── Data models ────────────────────────────────────────────────────────────────
data class ActivityItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val isCredit: Boolean = amount.startsWith("+")
)

data class NearbyRoute(
    val number: String,
    val name: String,
    val arrival: String,
    val fare: Int
)

// ── Sample data ────────────────────────────────────────────────────────────────
private val sampleActivities = listOf(
    ActivityItem("Bus Ride – CBD → Westlands",  "Today • 8:45 AM",   "- KES 50"),
    ActivityItem("Wallet Top Up",               "Yesterday • 6:10 PM","+ KES 200"),
    ActivityItem("Bus Ride – Ngong Rd → CBD",   "Mon • 7:20 AM",     "- KES 40"),
    ActivityItem("Loan Top-up",                 "Mon • 6:55 AM",     "+ KES 100"),
    ActivityItem("Bus Ride – Upperhill → Karen","Sun • 5:30 PM",     "- KES 60"),
)

private val nearbyRoutes = listOf(
    NearbyRoute("34", "CBD – Westlands",    "3 min",  50),
    NearbyRoute("11", "CBD – Ngong Rd",     "7 min",  40),
    NearbyRoute("46", "Upperhill – Karen",  "12 min", 60),
)

// ── Bottom nav ─────────────────────────────────────────────────────────────────
private data class NavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)
private val navItems = listOf(
    NavItem("Home",    Icons.Filled.Home,   Icons.Outlined.Home,   "dashboard"),
    NavItem("Routes",  Icons.Filled.Map,    Icons.Outlined.Map,    "bus_routes"),
    NavItem("Wallet",  Icons.Filled.Wallet, Icons.Outlined.Wallet, "wallet"),
    NavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, "profile"),
)

// ── Dashboard screen ───────────────────────────────────────────────────────────
@Composable
fun DashboardScreen(navController: NavHostController) {
    var selectedNav   by remember { mutableStateOf(0) }
    var showLoanPanel by remember { mutableStateOf(false) }
    var balanceVisible by remember { mutableStateOf(false) }

    val balanceAlpha by animateFloatAsState(
        targetValue   = if (balanceVisible) 1f else 0f,
        animationSpec = tween(900),
        label         = "balance"
    )

    LaunchedEffect(Unit) { balanceVisible = true }

    Scaffold(
        containerColor = BrandDark,
        bottomBar = {
            NavigationBar(
                containerColor = NavBg,
                tonalElevation = 0.dp,
                modifier       = Modifier
                    .shadow(12.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                navItems.forEachIndexed { i, item ->
                    NavigationBarItem(
                        selected = selectedNav == i,
                        onClick  = {
                            selectedNav = i
                            navController.navigate(item.route) {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon = {
                            Icon(
                                if (selectedNav == i) item.selectedIcon else item.unselectedIcon,
                                item.label, modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(item.label, fontSize = 10.sp,
                                fontWeight = if (selectedNav == i) FontWeight.SemiBold
                                else FontWeight.Normal)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = BrandTeal,
                            selectedTextColor   = BrandTeal,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = SubtleAccent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = backgroundGradient)
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            contentPadding      = PaddingValues(bottom = 20.dp)
        ) {

            // ── Header ──────────────────────────────────────────────────────
            item {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Good morning 👋", fontSize = 12.sp, color = TextSecondary)
                        Text("Adrey", fontSize = 22.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Notification bell
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SubtleAccent)
                                .clickable { }
                        ) {
                            Icon(Icons.Outlined.Notifications, null,
                                tint = TextSecondary, modifier = Modifier.size(20.dp))
                            // Badge
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ErrorRed)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-6).dp, y = 6.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        // Avatar
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tealGradient)
                                .clickable { navController.navigate("profile") }
                        ) {
                            Text("A", fontSize = 16.sp,
                                fontWeight = FontWeight.Black, color = BrandDark)
                        }
                    }
                }
            }

            // ── Balance card ─────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(brush = balanceGradient)
                        .padding(22.dp)
                ) {
                    // Decorative circle
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 40.dp, y = (-40).dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsBus, null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Available Balance", fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text     = "KES 540",
                            fontSize = 34.sp, fontWeight = FontWeight.Black,
                            color    = Color.White,
                            modifier = Modifier.alpha(balanceAlpha)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("12 Tokens  ·  ≈ 10 trips remaining",
                            fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(Modifier.height(18.dp))
                        // Action buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, null,
                                        tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Top Up", fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(loanGradient)
                                    .clickable { showLoanPanel = !showLoanPanel }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CreditScore, null,
                                        tint = BrandDark, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Loan Top-up", fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold, color = BrandDark)
                                }
                            }
                        }
                    }
                }
            }

            // ── Loan panel ───────────────────────────────────────────────────
            item {
                AnimatedVisibility(
                    visible  = showLoanPanel,
                    enter    = expandVertically() + fadeIn(),
                    exit     = shrinkVertically() + fadeOut(),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1C1400))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CreditScore, null,
                                        tint = LoanAmber, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Loan Top-up", fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, color = LoanAmber)
                                }
                                Icon(Icons.Default.Close, "Close",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                        .clickable { showLoanPanel = false })
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Available limit: KES 200",
                                fontSize = 13.sp, color = TextSecondary)
                            Text("Repay by next top-up. No interest for first 24hrs.",
                                fontSize = 11.sp, color = TextSecondary.copy(alpha = 0.7f))
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(50, 100, 150, 200).forEach { amt ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF2A1E00))
                                            .clickable { }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text("KES $amt", fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold, color = LoanAmber)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(loanGradient)
                                    .clickable { showLoanPanel = false }
                                    .padding(vertical = 12.dp)
                            ) {
                                Text("Confirm Loan Top-up", fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold, color = BrandDark)
                            }
                        }
                    }
                }
            }

            // ── Quick actions ─────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionItem("Book",    Icons.Default.DirectionsBus,  BrandTeal,  SubtleAccent)       { navController.navigate("bus_routes") }
                    ActionItem("Scan",    Icons.Default.QrCodeScanner,  BrandTeal,  SubtleAccent)       { }
                    ActionItem("Top Up",  Icons.Default.Add,            LoanAmber,  Color(0xFF1C1400))  { }
                    ActionItem("History", Icons.Default.History,        Color(0xFF7B8FD4), Color(0xFF141A35)) { }
                }
            }

            // ── Nearby routes header ──────────────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Nearby Routes", fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("See all", fontSize = 12.sp, color = BrandTeal,
                        modifier = Modifier.clickable { navController.navigate("bus_routes") })
                }
                Spacer(Modifier.height(10.dp))
            }

            // ── Nearby route cards ────────────────────────────────────────────
            items(nearbyRoutes) { route ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBgAlt)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SubtleAccent)
                    ) {
                        Text(route.number, fontSize = 12.sp,
                            fontWeight = FontWeight.Black, color = BrandTeal)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(route.name, fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold, color = TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessTime, null,
                                tint = BrandTeal, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(route.arrival, fontSize = 11.sp, color = BrandTeal)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("KES ${route.fare}", fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(tealGradient)
                                .clickable { navController.navigate("bus_routes") }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Book", fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, color = BrandDark)
                        }
                    }
                }
            }

            // ── Recent activity header ────────────────────────────────────────
            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Recent Activity", fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("See all", fontSize = 12.sp, color = BrandTeal,
                        modifier = Modifier.clickable { })
                }
                Spacer(Modifier.height(10.dp))
            }

            // ── Activity items ────────────────────────────────────────────────
            items(sampleActivities) { activity ->
                ActivityCard(
                    item     = activity,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ── Action item ────────────────────────────────────────────────────────────────
@Composable
fun ActionItem(
    label: String,
    icon: ImageVector,
    tint: Color    = BrandTeal,
    bgColor: Color = SubtleAccent,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor)
        ) {
            Icon(icon, contentDescription = label,
                tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = TextSecondary,
            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

// ── Activity card ──────────────────────────────────────────────────────────────
@Composable
fun ActivityCard(item: ActivityItem, modifier: Modifier = Modifier) {
    val isCredit  = item.amount.startsWith("+")
    val isLoan    = item.title.contains("Loan", ignoreCase = true)
    val iconBg    = when {
        isLoan   -> Color(0xFF1C1400)
        isCredit -> Color(0xFF0E2A1E)
        else     -> Color(0xFF141A35)
    }
    val iconTint  = when {
        isLoan   -> LoanAmber
        isCredit -> BrandTeal
        else     -> Color(0xFF7B8FD4)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBgAlt)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg)
        ) {
            Icon(
                imageVector = when {
                    isLoan   -> Icons.Default.CreditScore
                    isCredit -> Icons.Default.AddCard
                    else     -> Icons.Default.DirectionsBus
                },
                contentDescription = null,
                tint     = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, color = TextPrimary,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(item.subtitle, fontSize = 11.sp, color = TextSecondary)
        }
        Text(
            text       = item.amount,
            fontSize   = 13.sp,
            fontWeight = FontWeight.Bold,
            color      = if (isCredit) BrandTeal else TextPrimary
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(navController = rememberNavController())
}