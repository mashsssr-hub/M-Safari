package com.jean.m_safari.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.AuthViewModel
import com.jean.m_safari.data.UserRole
import com.jean.m_safari.data.UserViewModel

// ───────────────── COLORS ─────────────────

private val BrandTeal      = Color(0xFF00C9A7)
private val BrandTealLight = Color(0xFF4DFFD8)

private val BrandDark      = Color(0xFF0A0E1A)
private val BrandMid       = Color(0xFF0F1729)
private val BrandCard      = Color(0xFF121F3D)

private val TextPrimary    = Color(0xFFF0F4FF)
private val TextSecondary  = Color(0xFF8A96B0)

private val FieldBg        = Color(0xFF162035)
private val FieldBorder    = Color(0xFF243358)

private val ErrorRed       = Color(0xFFFF4D6D)
private val SuccessGreen   = Color(0xFF00E676)

// ───────────────── GRADIENTS ─────────────────

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(
        BrandDark,
        BrandMid,
        BrandCard
    ),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val accentGradient = Brush.linearGradient(
    colors = listOf(
        BrandTeal,
        BrandTealLight
    )
)

@Composable
fun SettingsScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel()
) {

    val currentUser by authViewModel.currentUser.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    // ───────────────── LOAD USER ─────────────────

    LaunchedEffect(Unit) {
        authViewModel.fetchCurrentUser()
    }

    // ───────────────── UPDATE FORM FIELDS ─────────────────

    LaunchedEffect(currentUser) {
        currentUser?.let {
            fullName = it.fullName
            phone = it.phone
            dob = it.dob
        }
    }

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

            Spacer(Modifier.height(10.dp))

            // ───────────────── HEADER ─────────────────

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Settings",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(28.dp))

            // ───────────────── PROFILE CARD ─────────────────

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BrandCard
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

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
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = BrandDark,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(Modifier.width(14.dp))

                        Column {

                            Text(
                                text = currentUser?.fullName ?: "Loading...",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = currentUser?.email ?: "",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // ROLE BADGE

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandTeal.copy(alpha = 0.12f)
                    ) {

                        Row(
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                when (currentUser?.role) {
                                    UserRole.SUPERADMIN ->
                                        Icons.Default.VerifiedUser
                                    UserRole.ADMIN ->
                                        Icons.Default.AdminPanelSettings
                                    else ->
                                        Icons.Default.Badge
                                },
                                contentDescription = null,
                                tint = BrandTeal,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = currentUser?.role?.uppercase() ?: "USER",
                                color = BrandTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // STATUS BADGE

                    Surface(
                        shape = RoundedCornerShape(50),
                        color =
                            if (currentUser?.status == "suspended")
                                ErrorRed.copy(alpha = 0.15f)
                            else
                                SuccessGreen.copy(alpha = 0.15f)
                    ) {

                        Row(
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                if (currentUser?.status == "suspended")
                                    Icons.Default.Block
                                else
                                    Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint =
                                    if (currentUser?.status == "suspended")
                                        ErrorRed
                                    else
                                        SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = currentUser?.status?.uppercase() ?: "ACTIVE",
                                color =
                                    if (currentUser?.status == "suspended")
                                        ErrorRed
                                    else
                                        SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ───────────────── EDIT PROFILE ─────────────────

            Text(
                text = "Edit Profile",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(14.dp))

            SettingsField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full Name",
                icon = Icons.Default.Person
            )

            Spacer(Modifier.height(12.dp))

            SettingsField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                icon = Icons.Default.Phone
            )

            Spacer(Modifier.height(12.dp))

            SettingsField(
                value = dob,
                onValueChange = { dob = it },
                label = "Date of Birth",
                icon = Icons.Default.CalendarMonth
            )

            Spacer(Modifier.height(20.dp))

            // SAVE PROFILE

            Button(
                onClick = {
                    userViewModel.updateProfile(
                        fullName = fullName,
                        phone = phone,
                        dob = dob
                    ) { success, response ->
                        message = response
                        isError = !success
                        if (success) {
                            authViewModel.fetchCurrentUser()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            accentGradient,
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "Save Changes",
                        color = BrandDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ───────────────── PASSWORD SECTION ─────────────────

            Text(
                text = "Change Password",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(14.dp))

            SettingsPasswordField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = "Current Password"
            )

            Spacer(Modifier.height(12.dp))

            SettingsPasswordField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "New Password"
            )

            Spacer(Modifier.height(12.dp))

            SettingsPasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password"
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    userViewModel.changePassword(
                        currentPassword = currentPassword,
                        newPassword = newPassword,
                        confirmPassword = confirmPassword
                    ) { success, response ->
                        message = response
                        isError = !success
                        if (success) {
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed
                )
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Update Password",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // ───────────────── MESSAGE ─────────────────

            if (message.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor =
                            if (isError)
                                ErrorRed.copy(alpha = 0.15f)
                            else
                                SuccessGreen.copy(alpha = 0.15f)
                    )
                ) {
                    Text(
                        text = message,
                        color =
                            if (isError)
                                ErrorRed
                            else
                                SuccessGreen,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(Modifier.height(18.dp))
            }

            // ───────────────── LOGOUT ─────────────────

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ErrorRed.copy(alpha = 0.12f)
                )
            ) {

                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = ErrorRed
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = "Logout",
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ───────────────── FIELD ─────────────────

@Composable
fun SettingsField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        leadingIcon = {

            Icon(
                icon,
                contentDescription = null
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,

            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,

            focusedBorderColor = BrandTeal,
            unfocusedBorderColor = FieldBorder
        )
    )
}

// ───────────────── PASSWORD FIELD ─────────────────

@Composable
fun SettingsPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        leadingIcon = {

            Icon(
                Icons.Default.Lock,
                contentDescription = null
            )
        },
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,

            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,

            focusedBorderColor = BrandTeal,
            unfocusedBorderColor = FieldBorder
        )
    )
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen(
        navController = rememberNavController()
    )
}
