package com.jean.m_safari.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.data.AuthUiState
import com.jean.m_safari.data.AuthViewModel
import com.jean.m_safari.data.UserRole
import com.jean.m_safari.navigation.ROUT_ADMIN
import com.jean.m_safari.navigation.ROUT_DASHBOARD
import com.jean.m_safari.navigation.ROUT_LOGIN
import com.jean.m_safari.navigation.ROUT_REGISTER
import com.jean.m_safari.navigation.ROUT_SUPERADMIN
import com.jean.m_safari.navigation.ROUT_VIEW_OPERATORS
import kotlinx.coroutines.delay

// ── Brand colors ───────────────────────────────────────────────────────────────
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
private val SubtleAccent   = Color(0xFF1A2E50)
private val SuccessBg      = Color(0xFF0E2A1E)

// ── Gradients ──────────────────────────────────────────────────────────────────
private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start  = Offset(0f, 0f),
    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)
private val accentGradient = Brush.linearGradient(
    colors = listOf(BrandTeal, BrandTealLight)
)
private val busIconGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00C9A7), Color(0xFF0077FF))
)

// ── Reusable field ─────────────────────────────────────────────────────────────
@Composable
private fun SafiriField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String = "",
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text          = label,
            color         = TextSecondary,
            fontSize      = 11.sp,
            fontWeight    = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier      = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        OutlinedTextField(
            value         = value,
            onValueChange = onValueChange,
            modifier      = Modifier.fillMaxWidth(),
            placeholder   = { Text(placeholder, color = Color(0xFF3D5070), fontSize = 14.sp) },
            leadingIcon   = {
                Icon(
                    imageVector        = leadingIcon,
                    contentDescription = null,
                    tint               = if (value.isNotEmpty()) BrandTeal else Color(0xFF3D5070),
                    modifier           = Modifier.size(18.dp)
                )
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector        = if (passwordVisible) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Hide" else "Show",
                            tint               = Color(0xFF3D5070),
                            modifier           = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible)
                PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine      = true,
            isError         = isError,
            shape           = RoundedCornerShape(14.dp),
            colors          = OutlinedTextFieldDefaults.colors(
                focusedTextColor        = TextPrimary,
                unfocusedTextColor      = TextPrimary,
                focusedContainerColor   = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor      = BrandTeal,
                unfocusedBorderColor    = FieldBorder,
                errorBorderColor        = ErrorRed,
                errorTextColor          = TextPrimary,
                cursorColor             = BrandTeal,
            )
        )
        AnimatedVisibility(visible = isError && errorMessage.isNotEmpty()) {
            Text(
                text     = errorMessage,
                color    = ErrorRed,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

// ── Login screen ───────────────────────────────────────────────────────────────
@Composable
fun LoginScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    registered: Boolean = false
) {
    // ── Form state ──
    var email    by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // ── Validation errors ──
    var emailError    by rememberSaveable { mutableStateOf("") }
    var passwordError by rememberSaveable { mutableStateOf("") }

    // ── ViewModel state ──
    val uiState  by authViewModel.uiState.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()
    val isLoading = uiState is AuthUiState.Loading

    // ── Registration success banner — auto-dismiss after 4s ──
    var showRegisteredBanner by remember { mutableStateOf(registered) }
    LaunchedEffect(registered) {
        if (registered) {
            showRegisteredBanner = true
            delay(4000)
            showRegisteredBanner = false
        }
    }

    // ── Entry animation ──
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    // ── Role-based navigation on success ──────────────────────────────────────
    // user       → DashboardScreen
    // admin      → AdminScreen
    // superadmin → ViewOperatorScreen
    LaunchedEffect(uiState, userRole) {
        if (uiState is AuthUiState.Success) {
            when (userRole) {
                UserRole.SUPERADMIN -> navController.navigate(ROUT_SUPERADMIN) {
                    popUpTo(ROUT_LOGIN) { inclusive = true }
                }
                UserRole.ADMIN -> navController.navigate(ROUT_ADMIN) {
                    popUpTo(ROUT_LOGIN) { inclusive = true }
                }
                else -> navController.navigate(ROUT_DASHBOARD) {
                    popUpTo(ROUT_LOGIN) { inclusive = true }
                }
            }
            authViewModel.resetState()
        }
    }

    // ── Local validation ──
    fun validate(): Boolean {
        var ok = true
        emailError = when {
            email.isBlank()      -> { ok = false; "Email is required" }
            !email.contains("@") -> { ok = false; "Enter a valid email" }
            else                 -> ""
        }
        passwordError = if (password.isBlank()) {
            ok = false; "Password is required"
        } else ""
        return ok
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
    ) {
        // Decorative blobs
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-80).dp, y = (-80).dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(BrandTeal.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 70.dp, y = 70.dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF0077FF).copy(alpha = 0.10f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        // Road line accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, BrandTeal.copy(alpha = 0.5f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Registration success banner ──
            AnimatedVisibility(
                visible = showRegisteredBanner,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { -20 }),
                exit    = fadeOut() + slideOutVertically()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SuccessBg)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint     = BrandTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text       = "Account created! Please sign in.",
                            color      = BrandTeal,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // ── Logo badge ──
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { -40 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(brush = busIconGradient)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.DirectionsBus,
                            contentDescription = "M-Safiri",
                            tint               = Color.White,
                            modifier           = Modifier.size(38.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text          = "m",
                            fontSize      = 26.sp,
                            fontWeight    = FontWeight.Black,
                            color         = BrandTeal,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text          = "-safiri",
                            fontSize      = 26.sp,
                            fontWeight    = FontWeight.Black,
                            color         = TextPrimary,
                            letterSpacing = (-1).sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(SubtleAccent)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text          = "🚌  Smart Bus Tokens",
                            fontSize      = 11.sp,
                            color         = BrandTeal,
                            fontWeight    = FontWeight.Medium,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            // ── Headline ──
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { -20 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text          = "Welcome back",
                        fontSize      = 22.sp,
                        fontWeight    = FontWeight.Bold,
                        color         = TextPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text      = "Sign in to continue your journey",
                        fontSize  = 13.sp,
                        color     = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Form card ──
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { 60 })
            ) {
                Surface(
                    shape          = RoundedCornerShape(28.dp),
                    color          = Color(0xFF0C1830).copy(alpha = 0.90f),
                    tonalElevation = 0.dp,
                    modifier       = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        SafiriField(
                            value         = email,
                            onValueChange = { email = it; emailError = "" },
                            label         = "EMAIL ADDRESS",
                            placeholder   = "you@example.com",
                            leadingIcon   = Icons.Default.Email,
                            keyboardType  = KeyboardType.Email,
                            isError       = emailError.isNotEmpty(),
                            errorMessage  = emailError
                        )

                        Spacer(Modifier.height(14.dp))

                        SafiriField(
                            value         = password,
                            onValueChange = { password = it; passwordError = "" },
                            label         = "PASSWORD",
                            placeholder   = "Enter your password",
                            leadingIcon   = Icons.Default.Lock,
                            keyboardType  = KeyboardType.Password,
                            isPassword    = true,
                            isError       = passwordError.isNotEmpty(),
                            errorMessage  = passwordError
                        )

                        // ── Forgot password ──
                        Text(
                            text       = "Forgot password?",
                            color      = BrandTeal,
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier   = Modifier
                                .align(Alignment.End)
                                .padding(top = 10.dp)
                                .clickable { navController.navigate("forgot_password") }
                        )

                        // ── Server-side error banner ──
                        AnimatedVisibility(visible = uiState is AuthUiState.Error) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2A0A10))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text      = (uiState as? AuthUiState.Error)?.message.orEmpty(),
                                    color     = ErrorRed,
                                    fontSize  = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier  = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        // ── Sign in button ──
                        Button(
                            onClick = {
                                if (validate()) {
                                    authViewModel.login(email, password)
                                }
                            },
                            enabled        = !isLoading,
                            modifier       = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape          = RoundedCornerShape(14.dp),
                            colors         = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = if (!isLoading) accentGradient
                                        else Brush.linearGradient(
                                            listOf(Color(0xFF2A2A2A), Color(0xFF1A1A1A))
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier    = Modifier.size(22.dp),
                                        color       = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Row(
                                        verticalAlignment     = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector        = Icons.Default.DirectionsBus,
                                            contentDescription = null,
                                            tint               = BrandDark,
                                            modifier           = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text          = "Sign In",
                                            fontSize      = 15.sp,
                                            fontWeight    = FontWeight.Bold,
                                            color         = BrandDark,
                                            letterSpacing = 0.3.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Divider ──
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = FieldBorder)
                Text(
                    text     = "  or continue with  ",
                    color    = TextSecondary,
                    fontSize = 12.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = FieldBorder)
            }

            Spacer(Modifier.height(16.dp))

            // ── Google button ──
            OutlinedButton(
                onClick  = { /* TODO: Google sign-in */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, FieldBorder)
            ) {
                Text("G", fontWeight = FontWeight.ExtraBold, color = BrandTeal, fontSize = 16.sp)
                Spacer(Modifier.width(10.dp))
                Text("Continue with Google", fontSize = 14.sp, color = TextSecondary)
            }

            Spacer(Modifier.height(28.dp))

            // ── Register link ──
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = TextSecondary, fontSize = 13.sp)
                Text(
                    text       = "Sign Up",
                    color      = BrandTeal,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.clickable {
                        navController.navigate(ROUT_REGISTER)
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Terms ──
            Text(
                text       = "By signing in you agree to our Terms of Service\nand Privacy Policy",
                color      = Color(0xFF3D5070),
                fontSize   = 11.sp,
                textAlign  = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun LoginScreenPreview() {
    LoginScreen(navController = rememberNavController())
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Registered banner")
@Composable
fun LoginScreenRegisteredPreview() {
    LoginScreen(navController = rememberNavController(), registered = true)
}