package com.jean.m_safari.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.UserUiState
import com.jean.m_safari.data.UserViewModel

// ───────────────── THEME ─────────────────

private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)

private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)

private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)

private val ErrorRed        = Color(0xFFFF4D6D)
private val SuccessGreen    = Color(0xFF00E676)

private val FieldBg         = Color(0xFF162035)
private val FieldBorder     = Color(0xFF243358)

private val backgroundGradient = Brush.linearGradient(
    listOf(
        BrandDark,
        BrandMid,
        BrandCard
    ),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

// ───────────────── SCREEN ─────────────────

@Composable
fun PasswordScreen(
    navController: NavHostController,
    userViewModel: UserViewModel = viewModel()
) {

    var currentPassword by rememberSaveable {
        mutableStateOf("")
    }

    var newPassword by rememberSaveable {
        mutableStateOf("")
    }

    var confirmPassword by rememberSaveable {
        mutableStateOf("")
    }

    var message by rememberSaveable {
        mutableStateOf("")
    }

    var isError by rememberSaveable {
        mutableStateOf(false)
    }

    var success by rememberSaveable {
        mutableStateOf(false)
    }

    val uiState by userViewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {

        when (uiState) {

            is UserUiState.Error -> {

                message = (uiState as UserUiState.Error).message
                isError = true
            }

            else -> {}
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

            // ───────────────── TOP BAR ─────────────────

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Change Password",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(30.dp))

            // ───────────────── HEADER ─────────────────

            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(
                    initialOffsetY = { -30 }
                )
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = BrandTeal,
                        modifier = Modifier.size(70.dp)
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "Secure Your Account",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Update your password regularly for better security",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // ───────────────── FORM CARD ─────────────────

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BrandCard
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    PasswordInputField(
                        label = "Current Password",
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    PasswordInputField(
                        label = "New Password",
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    PasswordInputField(
                        label = "Confirm Password",
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                        }
                    )

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {

                            userViewModel.changePassword(
                                currentPassword = currentPassword,
                                newPassword = newPassword,
                                confirmPassword = confirmPassword
                            ) { isSuccessful, response ->

                                message = response
                                isError = !isSuccessful

                                if (isSuccessful) {

                                    success = true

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
                            containerColor = BrandTeal
                        )
                    ) {

                        Text(
                            text = "Update Password",
                            color = BrandDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }

        // ───────────────── SUCCESS OVERLAY ─────────────────

        if (success) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.65f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BrandCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(60.dp)
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "Password Updated",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Your account password was changed successfully",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(22.dp))

                        Button(
                            onClick = {

                                success = false

                                navController.popBackStack()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandTeal
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Text(
                                text = "Done",
                                color = BrandDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────── PASSWORD FIELD ─────────────────

@Composable
fun PasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {

    var visible by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,

            visualTransformation =
                if (visible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),

            trailingIcon = {

                IconButton(
                    onClick = {
                        visible = !visible
                    }
                ) {

                    Icon(
                        if (visible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,

                        contentDescription = null,
                        tint = BrandTeal
                    )
                }
            },

            shape = RoundedCornerShape(16.dp),

            colors = OutlinedTextFieldDefaults.colors(

                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,

                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,

                focusedBorderColor = BrandTeal,
                unfocusedBorderColor = FieldBorder,

                cursorColor = BrandTeal
            )
        )
    }
}

// ───────────────── PREVIEW ─────────────────

@Preview(showBackground = true)
@Composable
fun PasswordScreenPreview() {

    PasswordScreen(
        navController = rememberNavController()
    )
}