package com.jean.m_safari.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.jean.m_safari.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class UserUiState {
    object Idle    : UserUiState()
    object Loading : UserUiState()
    object Success : UserUiState()
    data class Error(val message: String) : UserUiState()
}

class UserViewModel : ViewModel() {

    private val mAuth = FirebaseAuth.getInstance()
    private val dbRef = FirebaseDatabase
        .getInstance("https://m-safiri-614b2-default-rtdb.firebaseio.com")
        .getReference("Users")

    // ── Current user profile ───────────────────────────────────────────────────
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // ── All users (for superadmin ViewOperatorScreen) ──────────────────────────
    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    // ── Operators only (admins) ────────────────────────────────────────────────
    val operators: List<User>
        get() = _allUsers.value.filter {
            it.role == UserRole.ADMIN || it.role == UserRole.SUPERADMIN
        }

    // ── UI state for update operations ─────────────────────────────────────────
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Idle)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    // ── Real-time listener handle ──────────────────────────────────────────────
    private var userListener: ValueEventListener? = null

    // ── Fetch current logged-in user (one-time) ────────────────────────────────
    fun fetchCurrentUser() {
        val uid = mAuth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val snapshot       = dbRef.child(uid).get().await()
                _currentUser.value = snapshot.getValue(User::class.java)
            } catch (e: Exception) {
                _uiState.value = UserUiState.Error(e.message ?: "Failed to load profile")
            }
        }
    }

    // ── Listen to current user in real-time (live updates) ────────────────────
    fun listenToCurrentUser() {
        val uid = mAuth.currentUser?.uid ?: return
        userListener?.let { dbRef.child(uid).removeEventListener(it) }
        userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _currentUser.value = snapshot.getValue(User::class.java)
            }
            override fun onCancelled(error: DatabaseError) {
                _uiState.value = UserUiState.Error(error.message)
            }
        }
        dbRef.child(uid).addValueEventListener(userListener!!)
    }

    // ── Fetch all users (superadmin only) ──────────────────────────────────────
    fun fetchAllUsers() {
        viewModelScope.launch {
            try {
                val snapshot = dbRef.get().await()
                val users    = mutableListOf<User>()
                snapshot.children.forEach { child ->
                    child.getValue(User::class.java)?.let { users.add(it) }
                }
                _allUsers.value = users
            } catch (e: Exception) {
                _uiState.value = UserUiState.Error(e.message ?: "Failed to load users")
            }
        }
    }

    // ── Update profile (name, phone, dob) ─────────────────────────────────────
    fun updateProfile(
        fullName: String,
        phone: String,
        dob: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val uid = mAuth.currentUser?.uid ?: run {
            onResult(false, "Not logged in")
            return
        }

        if (fullName.isBlank()) {
            onResult(false, "Full name cannot be empty")
            return
        }

        viewModelScope.launch {
            try {
                val updates = mapOf(
                    "fullName" to fullName,
                    "phone"    to phone,
                    "dob"      to dob
                )
                dbRef.child(uid).updateChildren(updates).await()

                // Update local cache
                _currentUser.value = _currentUser.value?.copy(
                    fullName = fullName,
                    phone    = phone,
                    dob      = dob
                )
                onResult(true, "Profile updated successfully")
            } catch (e: Exception) {
                onResult(false, e.message ?: "Update failed")
            }
        }
    }

    // ── Change password ────────────────────────────────────────────────────────
    // Requires the user to re-authenticate with their current password first
    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val user  = mAuth.currentUser
        val email = user?.email

        if (user == null || email == null) {
            onResult(false, "Not logged in")
            return
        }
        if (currentPassword.isBlank()) {
            onResult(false, "Current password is required")
            return
        }
        if (newPassword.isBlank()) {
            onResult(false, "New password is required")
            return
        }
        if (newPassword.length < 6) {
            onResult(false, "New password must be at least 6 characters")
            return
        }
        if (newPassword != confirmPassword) {
            onResult(false, "Passwords do not match")
            return
        }
        if (currentPassword == newPassword) {
            onResult(false, "New password must be different from current")
            return
        }

        viewModelScope.launch {
            try {
                // Re-authenticate before changing password (Firebase requirement)
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                user.reauthenticate(credential).await()

                // Update password in Firebase Auth
                user.updatePassword(newPassword).await()

                onResult(true, "Password changed successfully")
            } catch (e: Exception) {
                val message = when {
                    e.message?.contains("wrong-password") == true ||
                            e.message?.contains("invalid-credential") == true ->
                        "Current password is incorrect"
                    e.message?.contains("weak-password") == true ->
                        "Password is too weak"
                    else -> e.message ?: "Password change failed"
                }
                onResult(false, message)
            }
        }
    }

    // ── Promote user to admin (superadmin only) ────────────────────────────────
    fun promoteToAdmin(targetUid: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                dbRef.child(targetUid).child("role").setValue(UserRole.ADMIN).await()
                // Refresh local list
                fetchAllUsers()
                onResult(true, "User promoted to admin")
            } catch (e: Exception) {
                onResult(false, e.message ?: "Promotion failed")
            }
        }
    }

    // ── Demote admin to user (superadmin only) ─────────────────────────────────
    fun demoteToUser(targetUid: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                dbRef.child(targetUid).child("role").setValue(UserRole.USER).await()
                fetchAllUsers()
                onResult(true, "Admin demoted to user")
            } catch (e: Exception) {
                onResult(false, e.message ?: "Demotion failed")
            }
        }
    }

    // ── Update operator status (active/suspended) ──────────────────────────────
    fun updateUserStatus(targetUid: String, status: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                dbRef.child(targetUid).child("status").setValue(status).await()
                fetchAllUsers()
                onResult(true, "Status updated to $status")
            } catch (e: Exception) {
                onResult(false, e.message ?: "Status update failed")
            }
        }
    }

    // ── Reset UI state ─────────────────────────────────────────────────────────
    fun resetState() {
        _uiState.value = UserUiState.Idle
    }

    // ── Cleanup listener on ViewModel cleared ──────────────────────────────────
    override fun onCleared() {
        super.onCleared()
        val uid = mAuth.currentUser?.uid
        if (uid != null && userListener != null) {
            dbRef.child(uid).removeEventListener(userListener!!)
        }
    }
}