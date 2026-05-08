package com.jean.m_safari.ui.screens.auth

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.platform.LocalContext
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
import com.jean.m_safari.navigation.ROUT_LOGIN
import com.jean.m_safari.navigation.ROUT_REGISTER
import java.util.Calendar
import java.util.Locale

// ── Brand colors ───────────────────────────────────────────────────────────────
private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)
private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)
private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)
private val FieldBg         = Color(0xFF162035)
private val FieldBorder     = Color(0xFF243358)
private val ErrorRed        = Color(0xFFFF4D6D)
private val SubtleAccent    = Color(0xFF1A2E50)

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
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null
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
        Box(modifier = Modifier.fillMaxWidth()) {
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
                readOnly        = readOnly,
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
            if (onClick != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onClick() }
                )
            }
        }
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

// ── Register screen ───────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navHostController: NavHostController, viewModel: AuthViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // ── Form state ──
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone    by rememberSaveable { mutableStateOf("") }
    var email    by rememberSaveable { mutableStateOf("") }
    var dob      by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // ── Validation errors ──
    var fullNameError by rememberSaveable { mutableStateOf("") }
    var phoneError    by rememberSaveable { mutableStateOf("") }
    var emailError    by rememberSaveable { mutableStateOf("") }
    var dobError      by rememberSaveable { mutableStateOf("") }
    var passwordError by rememberSaveable { mutableStateOf("") }

    // ── Entry animation ──
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    // ── Handle Success State ──
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            navHostController.navigate(ROUT_LOGIN) {
                popUpTo(ROUT_REGISTER) { inclusive = true }
            }
            viewModel.resetState()
        }
    }

    // ── Validation ──
    fun validate(): Boolean {
        var ok = true
        fullNameError = when {
            fullName.isBlank()  -> { ok = false; "Full name is required" }
            fullName.length < 3 -> { ok = false; "Enter your full name" }
            else                -> ""
        }
        phoneError = when {
            phone.isBlank()  -> { ok = false; "Phone number is required" }
            phone.length < 9 -> { ok = false; "Enter a valid phone number" }
            !phone.all { it.isDigit() || it == '+' }
                -> { ok = false; "Numbers only" }
            else             -> ""
        }
        emailError = when {
            email.isBlank()      -> { ok = false; "Email is required" }
            !email.contains("@") -> { ok = false; "Enter a valid email" }
            else                 -> ""
        }
        dobError = when {
            dob.isBlank() -> { ok = false; "Date of birth is required" }
            !dob.matches(Regex("""\d{2}/\d{2}/\d{4}"""))
                -> { ok = false; "Use DD/MM/YYYY format" }
            else          -> ""
        }
        passwordError = when {
            password.isBlank()  -> { ok = false; "Password is required" }
            password.length < 6 -> { ok = false; "Minimum 6 characters" }
            else                -> ""
        }
        return ok
    }

    // ── Date Picker Logic ──
    val calendar = Calendar.getInstance()
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dob = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    dayOfMonth, month + 1, year
                )
                dobError = ""
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            // Prevent selecting future dates
            datePicker.maxDate = calendar.timeInMillis
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
    ) {
        // Top-left blob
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
        // Bottom-right blob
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
        // Bottom road-line accent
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
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Logo + wordmark ──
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

            Spacer(Modifier.height(28.dp))

            // ── Headline ──
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn() + slideInVertically(initialOffsetY = { -20 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text          = "Create your account",
                        fontSize      = 22.sp,
                        fontWeight    = FontWeight.Bold,
                        color         = TextPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text      = "Book and manage bus tokens on the go",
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
                            value         = fullName,
                            onValueChange = { fullName = it; fullNameError = "" },
                            label         = "FULL NAME",
                            placeholder   = "e.g. Jane Wanjiru",
                            leadingIcon   = Icons.Default.Person,
                            isError       = fullNameError.isNotEmpty(),
                            errorMessage  = fullNameError
                        )

                        Spacer(Modifier.height(14.dp))

                        SafiriField(
                            value         = phone,
                            onValueChange = { phone = it; phoneError = "" },
                            label         = "PHONE NUMBER",
                            placeholder   = "e.g. +254712345678",
                            leadingIcon   = Icons.Default.Phone,
                            keyboardType  = KeyboardType.Phone,
                            isError       = phoneError.isNotEmpty(),
                            errorMessage  = phoneError
                        )

                        Spacer(Modifier.height(14.dp))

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
                            value         = dob,
                            onValueChange = { dob = it; dobError = "" },
                            label         = "DATE OF BIRTH",
                            placeholder   = "DD/MM/YYYY",
                            leadingIcon   = Icons.Default.CalendarMonth,
                            readOnly      = true,
                            onClick       = { datePickerDialog.show() },
                            isError       = dobError.isNotEmpty(),
                            errorMessage  = dobError
                        )

                        Spacer(Modifier.height(14.dp))

                        SafiriField(
                            value         = password,
                            onValueChange = { password = it; passwordError = "" },
                            label         = "PASSWORD",
                            placeholder   = "At least 6 characters",
                            leadingIcon   = Icons.Default.Lock,
                            keyboardType  = KeyboardType.Password,
                            isPassword    = true,
                            isError       = passwordError.isNotEmpty(),
                            errorMessage  = passwordError
                        )

                        Spacer(Modifier.height(28.dp))

                        // ── Create Account button ──
                        Button(
                            onClick = {
                                if (validate()) {
                                    viewModel.signup(fullName, email, phone, dob, password)
                                }
                            },
                            enabled = uiState !is AuthUiState.Loading,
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
                                        brush = accentGradient,
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState is AuthUiState.Loading) {
                                    CircularProgressIndicator(
                                        color = BrandDark,
                                        modifier = Modifier.size(24.dp),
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
                                            text          = "Create Account",
                                            fontSize      = 15.sp,
                                            fontWeight    = FontWeight.Bold,
                                            color         = BrandDark,
                                            letterSpacing = 0.3.sp
                                        )
                                    }
                                }
                            }
                        }

                        // ── Show Auth Error ──
                        if (uiState is AuthUiState.Error) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = (uiState as AuthUiState.Error).message,
                                color = ErrorRed,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // ── Already have account ──
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                text     = "Already have an account? ",
                                color    = TextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text       = "Sign In",
                                color      = BrandTeal,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.clickable {
                                    navHostController.navigate(ROUT_LOGIN)
                                }
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        // ── Terms ──
                        Text(
                            text       = "By registering you agree to our Terms of Service and Privacy Policy",
                            color      = Color(0xFF3D5070),
                            fontSize   = 11.sp,
                            textAlign  = TextAlign.Center,
                            lineHeight = 16.sp,
                            modifier   = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 960)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(navHostController = rememberNavController())
}