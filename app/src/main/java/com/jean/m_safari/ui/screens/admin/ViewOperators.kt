package com.jean.m_safari.ui.screens.operator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.AuthViewModel
import com.jean.m_safari.data.UserRole
import com.jean.m_safari.navigation.ROUT_LOGIN

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val CardBg          = Color(0xFF0C1830)
private val CardBgAlt       = Color(0xFF0E1F3A)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)
private val FieldBg         = Color(0xFF162035)
private val FieldBorder     = Color(0xFF243358)
private val SubtleAccent    = Color(0xFF1A2E50)
private val LoanAmber       = Color(0xFFFFB830)
private val ErrorRed        = Color(0xFFFF4D6D)
private val NavBg           = Color(0xFF0C1525)
private val GoldColor       = Color(0xFFFFD700)
private val GoldLight       = Color(0xFFFFF0A0)
private val PurpleAccent    = Color(0xFF7B5EA7)

// ── Gradients ──────────────────────────────────────────────────────────────────
private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)
private val tealGradient   = Brush.linearGradient(listOf(BrandTeal, BrandTealLight))
private val goldGradient   = Brush.linearGradient(listOf(GoldColor, GoldLight))
private val redGradient    = Brush.linearGradient(listOf(ErrorRed, Color(0xFFFF8FA3)))
private val purpleGradient = Brush.linearGradient(listOf(PurpleAccent, Color(0xFFB39DDB)))
private val loanGradient   = Brush.linearGradient(listOf(LoanAmber, Color(0xFFFFD580)))

// ── Sample data ────────────────────────────────────────────────────────────────
data class Operator(
    val uid: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val status: String,
    val routesManaged: Int,
    val lastActive: String
)

private val sampleOperators = listOf(
    Operator("1","Brian Omondi",  "brian@gmail.com",  "+254723456789", UserRole.ADMIN,      "Active",    3, "Today, 09:14"),
    Operator("2","Peter Kamau",   "peter@gmail.com",  "+254745678901", UserRole.ADMIN,      "Active",    5, "Today, 08:40"),
    Operator("3","Sarah Mutua",   "sarah@gmail.com",  "+254756789012", UserRole.ADMIN,      "Inactive",  2, "Yesterday"),
    Operator("4","Kevin Njoroge", "kevin@gmail.com",  "+254767890123", UserRole.ADMIN,      "Active",    4, "Today, 07:30"),
    Operator("5","Lucy Akinyi",   "lucy@gmail.com",   "+254778901234", UserRole.ADMIN,      "Suspended", 0, "3 days ago"),
)

// ── Bottom nav ─────────────────────────────────────────────────────────────────
private data class NavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
private val navItems = listOf(
    NavItem("Operators", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    NavItem("Users",     Icons.Filled.Group,              Icons.Outlined.Group),
    NavItem("Routes",    Icons.Filled.DirectionsBus,      Icons.Outlined.DirectionsBus),
    NavItem("System",    Icons.Filled.Settings,           Icons.Outlined.Settings),
)

// ── Role chip ──────────────────────────────────────────────────────────────────
@Composable
private fun RoleChip(role: String) {
    val (bg, fg) = when (role) {
        UserRole.SUPERADMIN -> Pair(Color(0xFF2A2000), GoldColor)
        UserRole.ADMIN      -> Pair(Color(0xFF0E1F3A), BrandTeal)
        else                -> Pair(SubtleAccent,      TextSecondary)
    }
    val label = when (role) {
        UserRole.SUPERADMIN -> "Superadmin"
        UserRole.ADMIN      -> "Admin"
        else                -> "User"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

// ── Status chip ────────────────────────────────────────────────────────────────
@Composable
private fun StatusChip(status: String) {
    val (bg, fg) = when (status) {
        "Active"    -> Pair(Color(0xFF0E2A1E), BrandTeal)
        "Inactive"  -> Pair(SubtleAccent,      TextSecondary)
        "Suspended" -> Pair(Color(0xFF2A0A10), ErrorRed)
        else        -> Pair(SubtleAccent,      TextSecondary)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

// ── Stat card ──────────────────────────────────────────────────────────────────
@Composable
private fun StatCard(
    label: String, value: String,
    icon: ImageVector, gradient: Brush,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(14.dp)
    ) {
        Column {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(gradient)
            ) {
                Icon(icon, null, tint = BrandDark, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = TextPrimary)
            Text(label, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

// ── Operator card ──────────────────────────────────────────────────────────────
@Composable
private fun OperatorCard(
    operator: Operator,
    authViewModel: AuthViewModel,
    onActionDone: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showConfirmDemote  by remember { mutableStateOf(false) }
    var showConfirmSuspend by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardBgAlt)
    ) {
        // ── Main row ──
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(tealGradient)
            ) {
                Text(
                    operator.name.take(2).uppercase(),
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Black,
                    color      = BrandDark
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(operator.name, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(operator.email, fontSize = 11.sp, color = TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoleChip(operator.role)
                    StatusChip(operator.status)
                }
            }
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                null, tint = TextSecondary, modifier = Modifier.size(20.dp)
            )
        }

        // ── Expanded detail ──
        AnimatedVisibility(
            visible = expanded,
            enter   = expandVertically() + fadeIn(),
            exit    = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF091525))
                    .padding(14.dp)
            ) {
                // Info rows
                listOf(
                    Pair(Icons.Default.Phone,        operator.phone),
                    Pair(Icons.Default.DirectionsBus,"${operator.routesManaged} routes managed"),
                    Pair(Icons.Default.AccessTime,   "Last active: ${operator.lastActive}"),
                ).forEach { (icon, text) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier          = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(icon, null,
                            tint     = TextSecondary,
                            modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(text, fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = FieldBorder.copy(alpha = 0.5f))
                Spacer(Modifier.height(14.dp))

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    // Demote to user
                    if (operator.role == UserRole.ADMIN) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1C1400))
                                .clickable { showConfirmDemote = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowDownward, null,
                                    tint     = LoanAmber,
                                    modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Demote", fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold, color = LoanAmber)
                            }
                        }
                    }

                    // Suspend / Unsuspend
                    val isSuspended = operator.status == "Suspended"
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSuspended) Color(0xFF0E2A1E) else Color(0xFF2A0A10)
                            )
                            .clickable { showConfirmSuspend = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (isSuspended) Icons.Default.CheckCircle
                                else             Icons.Default.Block,
                                null,
                                tint     = if (isSuspended) BrandTeal else ErrorRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (isSuspended) "Reinstate" else "Suspend",
                                fontSize   = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = if (isSuspended) BrandTeal else ErrorRed
                            )
                        }
                    }

                    // View activity
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SubtleAccent)
                            .clickable { }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, null,
                                tint = TextSecondary, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Activity", fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    // ── Demote confirm dialog ──
    if (showConfirmDemote) {
        AlertDialog(
            onDismissRequest  = { showConfirmDemote = false },
            containerColor    = CardBg,
            iconContentColor  = LoanAmber,
            titleContentColor = TextPrimary,
            textContentColor  = TextSecondary,
            icon = { Icon(Icons.Default.ArrowDownward, null, modifier = Modifier.size(28.dp)) },
            title = { Text("Demote ${operator.name}?") },
            text  = {
                Text("This will remove their admin access and set their role back to user.")
            },
            confirmButton = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(loanGradient)
                        .clickable {
                            authViewModel.demoteToUser(operator.uid) { success, msg ->
                                onActionDone(msg)
                            }
                            showConfirmDemote = false
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Confirm Demote", fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = BrandDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDemote = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // ── Suspend confirm dialog ──
    if (showConfirmSuspend) {
        val isSuspended = operator.status == "Suspended"
        AlertDialog(
            onDismissRequest  = { showConfirmSuspend = false },
            containerColor    = CardBg,
            iconContentColor  = if (isSuspended) BrandTeal else ErrorRed,
            titleContentColor = TextPrimary,
            textContentColor  = TextSecondary,
            icon = {
                Icon(
                    if (isSuspended) Icons.Default.CheckCircle else Icons.Default.Block,
                    null, modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(if (isSuspended) "Reinstate ${operator.name}?"
                else "Suspend ${operator.name}?")
            },
            text = {
                Text(
                    if (isSuspended)
                        "This will restore their admin access."
                    else
                        "This will temporarily disable their admin access."
                )
            },
            confirmButton = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSuspended) tealGradient else redGradient)
                        .clickable {
                            // TODO: update status in Firebase
                            onActionDone(
                                if (isSuspended) "${operator.name} reinstated"
                                else "${operator.name} suspended"
                            )
                            showConfirmSuspend = false
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (isSuspended) "Confirm Reinstate" else "Confirm Suspend",
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color      = BrandDark
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSuspend = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

// ── View Operator Screen ───────────────────────────────────────────────────────
@Composable
fun ViewOperatorScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    var selectedNav    by remember { mutableStateOf(0) }
    var searchQuery    by remember { mutableStateOf("") }
    var filterStatus   by remember { mutableStateOf("All") }
    var snackMessage   by remember { mutableStateOf<String?>(null) }
    var showAddDialog  by remember { mutableStateOf(false) }
    var visible        by remember { mutableStateOf(false) }

    val currentUser by authViewModel.currentUser.collectAsState()

    val filters = listOf("All", "Active", "Inactive", "Suspended")
    val filtered = sampleOperators.filter { op ->
        (filterStatus == "All" || op.status == filterStatus) &&
                (searchQuery.isBlank() ||
                        op.name.contains(searchQuery, true) ||
                        op.email.contains(searchQuery, true) ||
                        op.phone.contains(searchQuery, true))
    }

    LaunchedEffect(Unit) { visible = true }

    // Auto-dismiss snackbar
    LaunchedEffect(snackMessage) {
        if (snackMessage != null) {
            kotlinx.coroutines.delay(3000)
            snackMessage = null
        }
    }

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
                        onClick  = { selectedNav = i },
                        icon = {
                            Icon(
                                if (selectedNav == i) item.selectedIcon else item.unselectedIcon,
                                item.label, modifier = Modifier.size(21.dp)
                            )
                        },
                        label = {
                            Text(item.label, fontSize = 9.sp,
                                fontWeight = if (selectedNav == i) FontWeight.Bold
                                else FontWeight.Normal)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = GoldColor,
                            selectedTextColor   = GoldColor,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = Color(0xFF2A2000)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // ── Top bar ───────────────────────────────────────────────────
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF2A2000))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("SUPERADMIN", fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color      = GoldColor,
                                    letterSpacing = 1.sp)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("View Operators", fontSize = 20.sp,
                            fontWeight = FontWeight.Black, color = TextPrimary)
                        Text(currentUser?.fullName ?: "Loading…",
                            fontSize = 12.sp, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Add operator button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(goldGradient)
                                .clickable { showAddDialog = true }
                        ) {
                            Icon(Icons.Default.PersonAdd, null,
                                tint = BrandDark, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        // Logout
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SubtleAccent)
                                .clickable {
                                    authViewModel.logout()
                                    navController.navigate(ROUT_LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                        ) {
                            Icon(Icons.Default.Logout, null,
                                tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                HorizontalDivider(color = FieldBorder.copy(alpha = 0.4f), thickness = 0.5.dp)

                // ── Stats row ─────────────────────────────────────────────────
                AnimatedVisibility(
                    visible = visible,
                    enter   = fadeIn() + slideInVertically(initialOffsetY = { -20 })
                ) {
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard("Total",     "${sampleOperators.size}",
                            Icons.Default.AdminPanelSettings, goldGradient,   Modifier.weight(1f))
                        StatCard("Active",    "${sampleOperators.count { it.status == "Active" }}",
                            Icons.Default.CheckCircle,        tealGradient,   Modifier.weight(1f))
                        StatCard("Suspended", "${sampleOperators.count { it.status == "Suspended" }}",
                            Icons.Default.Block,              redGradient,    Modifier.weight(1f))
                        StatCard("Routes",    "${sampleOperators.sumOf { it.routesManaged }}",
                            Icons.Default.DirectionsBus,      purpleGradient, Modifier.weight(1f))
                    }
                }

                // ── Search ────────────────────────────────────────────────────
                OutlinedTextField(
                    value         = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder   = { Text("Search operators…",
                        color = Color(0xFF3D5070), fontSize = 13.sp) },
                    leadingIcon   = {
                        Icon(Icons.Default.Search, null,
                            tint = Color(0xFF3D5070), modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, null,
                                    tint = Color(0xFF3D5070), modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    modifier    = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape       = RoundedCornerShape(14.dp),
                    singleLine  = true,
                    colors      = OutlinedTextFieldDefaults.colors(
                        focusedTextColor        = TextPrimary,
                        unfocusedTextColor      = TextPrimary,
                        focusedContainerColor   = FieldBg,
                        unfocusedContainerColor = FieldBg,
                        focusedBorderColor      = GoldColor,
                        unfocusedBorderColor    = FieldBorder,
                        cursorColor             = GoldColor
                    )
                )

                Spacer(Modifier.height(12.dp))

                // ── Filter chips ──────────────────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier              = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    filters.forEach { f ->
                        val selected = filterStatus == f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(
                                    if (selected) goldGradient
                                    else Brush.linearGradient(listOf(SubtleAccent, SubtleAccent))
                                )
                                .clickable { filterStatus = f }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(f, fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = if (selected) BrandDark else TextSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Operator list ─────────────────────────────────────────────
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Operators (${filtered.size})", fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Export", fontSize = 12.sp, color = BrandTeal,
                        modifier = Modifier.clickable { })
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding      = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    modifier            = Modifier.fillMaxSize()
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Box(
                                modifier         = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.SearchOff, null,
                                        tint     = TextSecondary,
                                        modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("No operators found", color = TextSecondary,
                                        fontSize = 14.sp)
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.uid }) { op ->
                            OperatorCard(
                                operator    = op,
                                authViewModel = authViewModel,
                                onActionDone  = { msg -> snackMessage = msg }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }

            // ── Snackbar ──────────────────────────────────────────────────────
            AnimatedVisibility(
                visible  = snackMessage != null,
                enter    = fadeIn() + slideInVertically(initialOffsetY = { 40 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBgAlt)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(snackMessage.orEmpty(), color = TextPrimary, fontSize = 13.sp)
                }
            }
        }
    }

    // ── Add operator dialog ────────────────────────────────────────────────────
    if (showAddDialog) {
        var newEmail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest  = { showAddDialog = false },
            containerColor    = CardBg,
            iconContentColor  = GoldColor,
            titleContentColor = TextPrimary,
            textContentColor  = TextSecondary,
            icon  = { Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(28.dp)) },
            title = { Text("Promote to Admin") },
            text  = {
                Column {
                    Text("Enter the UID of the user you want to promote to admin.",
                        fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value         = newEmail,
                        onValueChange = { newEmail = it },
                        placeholder   = { Text("User UID", color = Color(0xFF3D5070)) },
                        modifier      = Modifier.fillMaxWidth(),
                        shape         = RoundedCornerShape(12.dp),
                        singleLine    = true,
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedTextColor        = TextPrimary,
                            unfocusedTextColor      = TextPrimary,
                            focusedContainerColor   = FieldBg,
                            unfocusedContainerColor = FieldBg,
                            focusedBorderColor      = GoldColor,
                            unfocusedBorderColor    = FieldBorder,
                            cursorColor             = GoldColor
                        )
                    )
                }
            },
            confirmButton = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(goldGradient)
                        .clickable {
                            if (newEmail.isNotBlank()) {
                                authViewModel.promoteToAdmin(newEmail) { success, msg ->
                                    snackMessage = msg
                                }
                                showAddDialog = false
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Promote", fontSize = 13.sp,
                        fontWeight = FontWeight.Bold, color = BrandDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ViewOperatorScreenPreview() {
    ViewOperatorScreen(navController = rememberNavController())
}