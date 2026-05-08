package com.jean.m_safari.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.AuthViewModel
import com.jean.m_safari.data.UserViewModel
import com.jean.m_safari.navigation.ROUT_LOGIN

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal      = Color(0xFF00C9A7)
private val BrandTealLight = Color(0xFF4DFFD8)
private val BrandDark      = Color(0xFF0A0E1A)
private val BrandMid       = Color(0xFF0F1729)
private val BrandCard      = Color(0xFF121F3D)
private val CardBgAlt      = Color(0xFF0E1F3A)
private val TextPrimary    = Color(0xFFF0F4FF)
private val TextSecondary  = Color(0xFF8A96B0)
private val FieldBg        = Color(0xFF162035)
private val FieldBorder    = Color(0xFF243358)
private val ErrorRed       = Color(0xFFFF4D6D)
private val SubtleAccent   = Color(0xFF1A2E50)

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)
private val tealGradient = Brush.linearGradient(listOf(BrandTeal, BrandTealLight))

// ── Profile menu item ──────────────────────────────────────────────────────────
@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    value: String = "",
    tint: Color = BrandTeal,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBgAlt)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SubtleAccent)
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            if (value.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(value, fontSize = 12.sp, color = TextSecondary)
            }
        }
        if (showChevron) {
            Icon(Icons.Default.ChevronRight, null,
                tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

// ── Profile screen ─────────────────────────────────────────────────────────────
@Composable
fun ProfileScreen(
    navController: NavHostController,
    userViewModel: UserViewModel  = viewModel(),
    authViewModel: AuthViewModel  = viewModel()
) {
    val user     by userViewModel.currentUser.collectAsState()
    var isEditing by remember { mutableStateOf(false) }
    var visible   by remember { mutableStateOf(false) }
    var snackMsg  by remember { mutableStateOf<String?>(null) }

    // Editable fields
    var editName  by rememberSaveable { mutableStateOf("") }
    var editPhone by rememberSaveable { mutableStateOf("") }
    var editDob   by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf("") }
    var isSaving  by remember { mutableStateOf(false) }

    // Fetch real user data on enter
    LaunchedEffect(Unit) {
        userViewModel.listenToCurrentUser()
        visible = true
    }

    // Populate edit fields when user loads
    LaunchedEffect(user) {
        if (user != null && editName.isBlank()) {
            editName  = user?.fullName ?: ""
            editPhone = user?.phone    ?: ""
            editDob   = user?.dob      ?: ""
        }
    }

    // Auto-dismiss snackbar
    LaunchedEffect(snackMsg) {
        if (snackMsg != null) {
            kotlinx.coroutines.delay(3000)
            snackMsg = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
    ) {
        // Blob
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-70).dp, y = (-70).dp)
                .background(
                    Brush.radialGradient(listOf(BrandTeal.copy(alpha = 0.10f), Color.Transparent)),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 48.dp)
        ) {

            // ── Top bar ──
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("My Profile", fontSize = 20.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isEditing) {
                        // Cancel
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SubtleAccent)
                                .clickable {
                                    isEditing = false
                                    editName  = user?.fullName ?: ""
                                    editPhone = user?.phone    ?: ""
                                    editDob   = user?.dob      ?: ""
                                    nameError = ""
                                }
                        ) {
                            Icon(Icons.Default.Close, null,
                                tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                    // Edit / Save
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isEditing) tealGradient else Brush.linearGradient(listOf(SubtleAccent, SubtleAccent)))
                            .clickable {
                                if (isEditing) {
                                    // Save
                                    if (editName.isBlank()) {
                                        nameError = "Name cannot be empty"
                                        return@clickable
                                    }
                                    isSaving = true
                                    userViewModel.updateProfile(editName, editPhone, editDob) { success, msg ->
                                        isSaving  = false
                                        isEditing = false
                                        snackMsg  = msg
                                    }
                                } else {
                                    isEditing = true
                                }
                            }
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier    = Modifier.size(16.dp),
                                color       = BrandDark,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                null,
                                tint     = if (isEditing) BrandDark else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Avatar + name ──
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { -20 })
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier            = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(tealGradient)
                    ) {
                        Text(
                            text = (user?.fullName ?: "?").take(2).uppercase(),
                            fontSize   = 28.sp,
                            fontWeight = FontWeight.Black,
                            color      = BrandDark
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text       = user?.fullName ?: "Loading…",
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color      = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(user?.email ?: "", fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    // Role badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(SubtleAccent)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = (user?.role ?: "user").replaceFirstChar { it.uppercase() },
                            fontSize   = 11.sp,
                            color      = BrandTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Editable info card ──
            Surface(
                shape          = RoundedCornerShape(24.dp),
                color          = Color(0xFF0C1830).copy(alpha = 0.90f),
                tonalElevation = 0.dp,
                modifier       = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Personal Information", fontSize = 13.sp,
                        color = TextSecondary, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(16.dp))

                    if (isEditing) {
                        // ── Edit mode ──
                        EditField("FULL NAME",    editName,  { editName  = it }, Icons.Default.Person,
                            isError = nameError.isNotEmpty(), errorMessage = nameError)
                        Spacer(Modifier.height(12.dp))
                        EditField("PHONE NUMBER", editPhone, { editPhone = it }, Icons.Default.Phone,
                            keyboardType = KeyboardType.Phone)
                        Spacer(Modifier.height(12.dp))
                        EditField("DATE OF BIRTH", editDob,  { editDob  = it }, Icons.Default.CalendarMonth,
                            placeholder = "DD/MM/YYYY", keyboardType = KeyboardType.Number)
                    } else {
                        // ── View mode ──
                        InfoRow(Icons.Default.Person,        "Full Name",  user?.fullName ?: "—")
                        InfoRow(Icons.Default.Email,         "Email",      user?.email    ?: "—")
                        InfoRow(Icons.Default.Phone,         "Phone",      user?.phone    ?: "—")
                        InfoRow(Icons.Default.CalendarMonth, "Date of Birth", user?.dob   ?: "—")
                        InfoRow(Icons.Default.Badge,         "User ID",    user?.uid?.take(12)?.plus("…") ?: "—")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Account actions ──
            Text("Account", fontSize = 13.sp, color = TextSecondary,
                fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileMenuItem(
                    icon  = Icons.Default.Lock,
                    label = "Change Password",
                    value = "Update your password"
                ) { navController.navigate("change_password") }

                ProfileMenuItem(
                    icon  = Icons.Outlined.Notifications,
                    label = "Notifications",
                    value = "Manage alerts"
                ) { /* navigate to notifications settings */ }

                ProfileMenuItem(
                    icon  = Icons.Default.Shield,
                    label = "Privacy & Security"
                ) { /* navigate to privacy */ }

                ProfileMenuItem(
                    icon  = Icons.Default.HelpOutline,
                    label = "Help & Support"
                ) { /* navigate to help */ }

                ProfileMenuItem(
                    icon        = Icons.Default.Logout,
                    label       = "Sign Out",
                    tint        = ErrorRed,
                    showChevron = false
                ) {
                    authViewModel.logout()
                    navController.navigate(ROUT_LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }

        // ── Snackbar ──
        AnimatedVisibility(
            visible  = snackMsg != null,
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
                Text(snackMsg.orEmpty(), color = TextPrimary, fontSize = 13.sp)
            }
        }
    }
}

// ── Info row (read-only) ───────────────────────────────────────────────────────
@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = BrandTeal.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 10.sp, color = TextSecondary, letterSpacing = 0.5.sp)
            Text(value, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        }
    }
    HorizontalDivider(color = Color(0xFF243358).copy(alpha = 0.5f), thickness = 0.5.dp)
}

// ── Editable field ─────────────────────────────────────────────────────────────
@Composable
private fun EditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String = ""
) {
    Column {
        Text(label, color = Color(0xFF8A96B0), fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        OutlinedTextField(
            value         = value,
            onValueChange = onValueChange,
            modifier      = Modifier.fillMaxWidth(),
            placeholder   = { Text(placeholder.ifBlank { "Enter $label" },
                color = Color(0xFF3D5070), fontSize = 14.sp) },
            leadingIcon   = {
                Icon(leadingIcon, null,
                    tint     = if (value.isNotEmpty()) BrandTeal else Color(0xFF3D5070),
                    modifier = Modifier.size(18.dp))
            },
            singleLine      = true,
            isError         = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape           = RoundedCornerShape(14.dp),
            colors          = OutlinedTextFieldDefaults.colors(
                focusedTextColor        = Color(0xFFF0F4FF),
                unfocusedTextColor      = Color(0xFFF0F4FF),
                focusedContainerColor   = Color(0xFF162035),
                unfocusedContainerColor = Color(0xFF162035),
                focusedBorderColor      = BrandTeal,
                unfocusedBorderColor    = Color(0xFF243358),
                errorBorderColor        = Color(0xFFFF4D6D),
                cursorColor             = BrandTeal,
            )
        )
        AnimatedVisibility(visible = isError && errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color(0xFFFF4D6D), fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(navController = rememberNavController())
}