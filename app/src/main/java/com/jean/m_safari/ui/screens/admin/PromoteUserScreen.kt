package com.jean.m_safari.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.database.FirebaseDatabase
import com.jean.m_safari.data.UserRole
import kotlinx.coroutines.tasks.await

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

private val backgroundGradient = Brush.linearGradient(
    colors = listOf(BrandDark, BrandMid, BrandCard),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

// ───────────────────────────────────────────────────────────────────────────────
// SCREEN
// ───────────────────────────────────────────────────────────────────────────────

@Composable
fun PromoteUserScreen(
    navController: NavHostController
) {

    // Moved dbRef inside the onClick handler to fix the "FirebaseApp is not initialized"
    // error during Compose Preview. Initializing Firebase at the top level of a Composable
    // causes it to run during preview rendering, where Firebase is not available.

    var email by rememberSaveable { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(40.dp))

            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = BrandTeal,
                modifier = Modifier.size(70.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Promote User",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Grant admin privileges",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(30.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },

                label = {
                    Text("User Email")
                },

                leadingIcon = {
                    Icon(
                        Icons.Default.Email,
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

            if (error.isNotEmpty()) {

                Spacer(Modifier.height(12.dp))

                Text(
                    text = error,
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            if (success.isNotEmpty()) {

                Spacer(Modifier.height(12.dp))

                Text(
                    text = success,
                    color = BrandTeal,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            // ───────────────────────────────────────────────────────────
            // PROMOTE BUTTON
            // ───────────────────────────────────────────────────────────

            Button(
                onClick = {

                    if (email.isBlank()) {
                        error = "Email required"
                        return@Button
                    }

                    loading = true
                    error = ""
                    success = ""

                    // Initialize Firebase Database reference here, only when the button is clicked.
                    val dbRef = FirebaseDatabase
                        .getInstance("https://m-safiri-614b2-default-rtdb.firebaseio.com")
                        .getReference("Users")

                    dbRef.get().addOnSuccessListener { snapshot ->

                        var found = false

                        snapshot.children.forEach { child ->

                            val userEmail =
                                child.child("email")
                                    .getValue(String::class.java)

                            if (userEmail == email) {

                                found = true

                                child.ref
                                    .child("role")
                                    .setValue(UserRole.ADMIN)

                                    .addOnSuccessListener {

                                        loading = false

                                        success =
                                            "User promoted to admin"
                                    }

                                    .addOnFailureListener {

                                        loading = false

                                        error =
                                            it.message
                                                ?: "Promotion failed"
                                    }
                            }
                        }

                        if (!found) {

                            loading = false
                            error = "User not found"
                        }

                    }.addOnFailureListener {

                        loading = false

                        error =
                            it.message
                                ?: "Database error"
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(14.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandTeal
                )
            ) {

                if (loading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "Promote To Admin",
                        color = BrandDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
@Preview(showBackground = true)
fun PromoteUserScreenPreview() {
    PromoteUserScreen(rememberNavController())
}