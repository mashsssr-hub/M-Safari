package com.jean.m_safari.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.jean.m_safari.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ───────────────────────────────────────────────────────────────────────────────
// AUTH UI STATE
// ───────────────────────────────────────────────────────────────────────────────

sealed class AuthUiState {

    object Idle : AuthUiState()

    object Loading : AuthUiState()

    object Success : AuthUiState()

    data class Error(
        val message: String
    ) : AuthUiState()
}

// ───────────────────────────────────────────────────────────────────────────────
// USER ROLES
// ───────────────────────────────────────────────────────────────────────────────

object UserRole {

    const val USER = "user"

    const val ADMIN = "admin"

    const val SUPERADMIN = "superadmin"
}

// ───────────────────────────────────────────────────────────────────────────────
// AUTH VIEWMODEL
// ───────────────────────────────────────────────────────────────────────────────

class AuthViewModel : ViewModel() {

    // ───────────────────────────────────────────────────────────────────────────
    // FIREBASE
    // ───────────────────────────────────────────────────────────────────────────

    private val auth = FirebaseAuth.getInstance()

    private val dbRef = FirebaseDatabase
        .getInstance("https://m-safiri-614b2-default-rtdb.firebaseio.com")
        .getReference("Users")

    // ───────────────────────────────────────────────────────────────────────────
    // UI STATE
    // ───────────────────────────────────────────────────────────────────────────

    private val _uiState =
        MutableStateFlow<AuthUiState>(AuthUiState.Idle)

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    // ───────────────────────────────────────────────────────────────────────────
    // CURRENT USER
    // ───────────────────────────────────────────────────────────────────────────

    private val _currentUser =
        MutableStateFlow<User?>(null)

    val currentUser: StateFlow<User?> =
        _currentUser.asStateFlow()

    // ───────────────────────────────────────────────────────────────────────────
    // USER ROLE
    // ───────────────────────────────────────────────────────────────────────────

    private val _userRole =
        MutableStateFlow<String?>(null)

    val userRole: StateFlow<String?> =
        _userRole.asStateFlow()

    // ───────────────────────────────────────────────────────────────────────────
    // REGISTRATION SUCCESS
    // ───────────────────────────────────────────────────────────────────────────

    private val _registrationSuccess =
        MutableStateFlow(false)

    val registrationSuccess: StateFlow<Boolean> =
        _registrationSuccess.asStateFlow()

    // ───────────────────────────────────────────────────────────────────────────
    // ROLE HELPERS
    // ───────────────────────────────────────────────────────────────────────────

    fun isUser(): Boolean {
        return _userRole.value == UserRole.USER
    }

    fun isAdmin(): Boolean {
        return _userRole.value == UserRole.ADMIN
    }

    fun isSuperAdmin(): Boolean {
        return _userRole.value == UserRole.SUPERADMIN
    }

    fun hasAdminAccess(): Boolean {
        return _userRole.value == UserRole.ADMIN ||
                _userRole.value == UserRole.SUPERADMIN
    }

    // ───────────────────────────────────────────────────────────────────────────
    // NAVIGATION HELPER
    // ───────────────────────────────────────────────────────────────────────────

    fun getRedirectRoute(): String {

        return when (_userRole.value) {

            UserRole.SUPERADMIN -> {
                "superadmin_dashboard"
            }

            UserRole.ADMIN -> {
                "admin_dashboard"
            }

            else -> {
                "dashboard"
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // FETCH CURRENT USER
    // ───────────────────────────────────────────────────────────────────────────

    fun fetchCurrentUser() {

        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {

            try {

                val snapshot = dbRef
                    .child(uid)
                    .get()
                    .await()

                val user = snapshot
                    .getValue(User::class.java)

                _currentUser.value = user

                _userRole.value =
                    user?.role ?: UserRole.USER

            } catch (e: Exception) {

                _uiState.value = AuthUiState.Error(
                    e.message ?: "Failed to fetch user"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // SIGN UP
    // ───────────────────────────────────────────────────────────────────────────

    fun signup(
        fullName: String,
        email: String,
        phone: String,
        dob: String,
        password: String
    ) {

        // ── Validation ───────────────────────────────────────────────────────

        if (
            fullName.isBlank() ||
            email.isBlank() ||
            phone.isBlank() ||
            dob.isBlank() ||
            password.isBlank()
        ) {

            _uiState.value = AuthUiState.Error(
                "All fields are required"
            )

            return
        }

        if (password.length < 6) {

            _uiState.value = AuthUiState.Error(
                "Password must be at least 6 characters"
            )

            return
        }

        _uiState.value = AuthUiState.Loading

        viewModelScope.launch {

            try {

                // ── Create Firebase Auth Account ───────────────────────────

                val result = auth
                    .createUserWithEmailAndPassword(
                        email,
                        password
                    )
                    .await()

                val uid = result.user?.uid
                    ?: throw Exception("Failed to get user ID")

                // ── Create User Object ────────────────────────────────────

                val user = User(
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    dob = dob,
                    uid = uid,
                    role = UserRole.USER,
                    status = "active"
                )

                // ── Save User To Realtime Database ────────────────────────

                dbRef
                    .child(uid)
                    .setValue(user)
                    .await()

                // ── Save State ────────────────────────────────────────────

                _currentUser.value = user

                _userRole.value = UserRole.USER

                _registrationSuccess.value = true

                _uiState.value = AuthUiState.Success

            } catch (e: Exception) {

                _uiState.value = AuthUiState.Error(
                    e.message ?: "Signup failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // LOGIN
    // ───────────────────────────────────────────────────────────────────────────

    fun login(
        email: String,
        password: String
    ) {

        if (email.isBlank() || password.isBlank()) {

            _uiState.value = AuthUiState.Error(
                "Email and password required"
            )

            return
        }

        _uiState.value = AuthUiState.Loading

        viewModelScope.launch {

            try {

                // ── Firebase Login ───────────────────────────────────────

                auth
                    .signInWithEmailAndPassword(
                        email,
                        password
                    )
                    .await()

                val uid = auth.currentUser?.uid
                    ?: throw Exception("User not found")

                // ── Fetch User Profile ───────────────────────────────────

                val snapshot = dbRef
                    .child(uid)
                    .get()
                    .await()

                val user = snapshot
                    .getValue(User::class.java)

                if (user == null) {

                    _uiState.value = AuthUiState.Error(
                        "User profile not found"
                    )

                    return@launch
                }

                // ── Check Status ─────────────────────────────────────────

                if (user.status == "suspended") {

                    auth.signOut()

                    _uiState.value = AuthUiState.Error(
                        "Account suspended"
                    )

                    return@launch
                }

                // ── Save User State ──────────────────────────────────────

                _currentUser.value = user

                _userRole.value = user.role

                _uiState.value = AuthUiState.Success

            } catch (e: Exception) {

                _uiState.value = AuthUiState.Error(
                    e.message ?: "Login failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // PROMOTE USER TO ADMIN
    // ───────────────────────────────────────────────────────────────────────────

    fun promoteToAdmin(
        targetUid: String,
        onResult: (Boolean, String) -> Unit
    ) {

        if (!isSuperAdmin()) {

            onResult(
                false,
                "Only superadmins can promote users"
            )

            return
        }

        viewModelScope.launch {

            try {

                dbRef
                    .child(targetUid)
                    .child("role")
                    .setValue(UserRole.ADMIN)
                    .await()

                onResult(
                    true,
                    "User promoted to admin"
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Promotion failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // DEMOTE ADMIN TO USER
    // ───────────────────────────────────────────────────────────────────────────

    fun demoteToUser(
        targetUid: String,
        onResult: (Boolean, String) -> Unit
    ) {

        if (!isSuperAdmin()) {

            onResult(
                false,
                "Only superadmins can demote admins"
            )

            return
        }

        viewModelScope.launch {

            try {

                dbRef
                    .child(targetUid)
                    .child("role")
                    .setValue(UserRole.USER)
                    .await()

                onResult(
                    true,
                    "Admin demoted to user"
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Demotion failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // MAKE SUPERADMIN
    // USE ONLY FOR INITIAL SETUP
    // ───────────────────────────────────────────────────────────────────────────

    fun makeSuperAdmin(
        targetUid: String,
        onResult: (Boolean, String) -> Unit
    ) {

        viewModelScope.launch {

            try {

                dbRef
                    .child(targetUid)
                    .child("role")
                    .setValue(UserRole.SUPERADMIN)
                    .await()

                onResult(
                    true,
                    "Superadmin created"
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Failed to create superadmin"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // SUSPEND USER
    // ───────────────────────────────────────────────────────────────────────────

    fun suspendUser(
        targetUid: String,
        onResult: (Boolean, String) -> Unit
    ) {

        if (!isSuperAdmin()) {

            onResult(
                false,
                "Only superadmins allowed"
            )

            return
        }

        viewModelScope.launch {

            try {

                dbRef
                    .child(targetUid)
                    .child("status")
                    .setValue("suspended")
                    .await()

                onResult(
                    true,
                    "User suspended"
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Suspension failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // ACTIVATE USER
    // ───────────────────────────────────────────────────────────────────────────

    fun activateUser(
        targetUid: String,
        onResult: (Boolean, String) -> Unit
    ) {

        if (!isSuperAdmin()) {

            onResult(
                false,
                "Only superadmins allowed"
            )

            return
        }

        viewModelScope.launch {

            try {

                dbRef
                    .child(targetUid)
                    .child("status")
                    .setValue("active")
                    .await()

                onResult(
                    true,
                    "User activated"
                )

            } catch (e: Exception) {

                onResult(
                    false,
                    e.message ?: "Activation failed"
                )
            }
        }
    }

    // ───────────────────────────────────────────────────────────────────────────
    // LOGOUT
    // ───────────────────────────────────────────────────────────────────────────

    fun logout() {

        auth.signOut()

        _uiState.value = AuthUiState.Idle

        _currentUser.value = null

        _userRole.value = null

        _registrationSuccess.value = false
    }

    // ───────────────────────────────────────────────────────────────────────────
    // RESET STATE
    // ───────────────────────────────────────────────────────────────────────────

    fun resetState() {

        _uiState.value = AuthUiState.Idle

        _registrationSuccess.value = false
    }

    // ───────────────────────────────────────────────────────────────────────────
    // CHECK LOGIN
    // ───────────────────────────────────────────────────────────────────────────

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}