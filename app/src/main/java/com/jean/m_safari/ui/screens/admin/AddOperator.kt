package com.jean.m_safari.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

// ───────────────────────────────────────────────────────────────────────────────
// COLORS
// ───────────────────────────────────────────────────────────────────────────────

private val BrandTeal = Color(0xFF00C9A7)
private val BrandTealLight = Color(0xFF4DFFD8)
private val BrandDark = Color(0xFF0A0E1A)
private val BrandMid = Color(0xFF0F1729)
private val BrandCard = Color(0xFF121F3D)
private val TextPrimary = Color(0xFFF0F4FF)
private val TextSecondary = Color(0xFF8A96B0)
private val FieldBg = Color(0xFF162035)
private val FieldBorder = Color(0xFF243358)
private val ErrorRed = Color(0xFFFF4D6D)

// ───────────────────────────────────────────────────────────────────────────────
// GRADIENTS
// ───────────────────────────────────────────────────────────────────────────────

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val accentGradient = Brush.linearGradient(
    colors = listOf(BrandTeal, BrandTealLight)
)

// ───────────────────────────────────────────────────────────────────────────────
// DATA MODEL
// ───────────────────────────────────────────────────────────────────────────────

data class Operator(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val sacco: String = "",
    val busNumber: String = "",
    val route: String = ""
)

// ───────────────────────────────────────────────────────────────────────────────
// SCREEN
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun AddOperatorScreen(
    navController: NavHostController
) {

    val scope = rememberCoroutineScope()

    val dbRef = FirebaseDatabase
        .getInstance("https://m-safiri-614b2-default-rtdb.firebaseio.com")
        .getReference("Operators")

    // ── Form State ───────────────────────────────────────────────────────────

    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var sacco by rememberSaveable { mutableStateOf("") }
    var busNumber by rememberSaveable { mutableStateOf("") }
    var route by rememberSaveable { mutableStateOf("") }

    // ── UI State ─────────────────────────────────────────────────────────────

    var error by remember { mutableStateOf("") }
    var success by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // ─────────────────────────────────────────────────────────────────────────

    fun validate(): Boolean {

        return when {

            name.isBlank() -> {
                error = "Operator name required"
                false
            }

            phone.length < 9 -> {
                error = "Valid phone number required"
                false
            }

            sacco.isBlank() -> {
                error = "Sacco/company required"
                false
            }

            busNumber.isBlank() -> {
                error = "Bus number required"
                false
            }

            route.isBlank() -> {
                error = "Route required"
                false
            }

            else -> {
                error = ""
                true
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Add Operator",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Register a new bus operator",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(28.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BrandCard,
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    OperatorField(
                        value = name,
                        onChange = { name = it },
                        label = "Operator Name",
                        icon = Icons.Default.Person
                    )

                    Spacer(Modifier.height(14.dp))

                    OperatorField(
                        value = phone,
                        onChange = { phone = it },
                        label = "Phone Number",
                        icon = Icons.Default.Phone
                    )

                    Spacer(Modifier.height(14.dp))

                    OperatorField(
                        value = sacco,
                        onChange = { sacco = it },
                        label = "Sacco / Company",
                        icon = Icons.Default.Badge
                    )

                    Spacer(Modifier.height(14.dp))

                    OperatorField(
                        value = busNumber,
                        onChange = { busNumber = it },
                        label = "Bus Number / Plate",
                        icon = Icons.Default.DirectionsBus
                    )

                    Spacer(Modifier.height(14.dp))

                    OperatorField(
                        value = route,
                        onChange = { route = it },
                        label = "Route",
                        icon = Icons.Default.Route
                    )

                    // ── Error ─────────────────────────────────────────────

                    if (error.isNotEmpty()) {

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = error,
                            color = ErrorRed,
                            fontSize = 12.sp
                        )
                    }

                    // ── Success ───────────────────────────────────────────

                    if (success.isNotEmpty()) {

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = success,
                            color = BrandTeal,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // ── Save Button ──────────────────────────────────────

                    Button(
                        onClick = {

                            if (!validate()) return@Button

                            isLoading = true
                            error = ""
                            success = ""

                            val operatorId = dbRef.push().key!!

                            val operator = Operator(
                                id = operatorId,
                                name = name,
                                phone = phone,
                                sacco = sacco,
                                busNumber = busNumber,
                                route = route
                            )

                            scope.launch {

                                dbRef.child(operatorId)
                                    .setValue(operator)
                                    .addOnSuccessListener {

                                        isLoading = false

                                        success = "Operator saved successfully"

                                        name = ""
                                        phone = ""
                                        sacco = ""
                                        busNumber = ""
                                        route = ""
                                    }

                                    .addOnFailureListener {

                                        isLoading = false

                                        error = it.message
                                            ?: "Failed to save operator"
                                    }
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),

                        shape = RoundedCornerShape(14.dp),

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
                                    RoundedCornerShape(14.dp)
                                ),

                            contentAlignment = Alignment.Center
                        ) {

                            if (isLoading) {

                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )

                            } else {

                                Text(
                                    text = "Save Operator",
                                    color = BrandDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────────────────────────────────────────────────────────────
// REUSABLE FIELD
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun OperatorField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: ImageVector
) {

    OutlinedTextField(
        value = value,
        onValueChange = onChange,

        label = {
            Text(label)
        },

        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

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

// ───────────────────────────────────────────────────────────────────────────────
// PREVIEW
// ───────────────────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun AddOperatorScreenPreview() {

    AddOperatorScreen(
        navController = rememberNavController()
    )
}