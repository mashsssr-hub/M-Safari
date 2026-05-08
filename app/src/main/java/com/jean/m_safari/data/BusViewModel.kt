package com.jean.m_safari.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.FirebaseDatabase
import com.jean.m_safari.models.BusRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class RouteUiState {

    object Idle : RouteUiState()

    object Loading : RouteUiState()

    object Success : RouteUiState()

    data class Error(
        val message: String
    ) : RouteUiState()
}

class BusRouteViewModel : ViewModel() {

    private val dbRef = FirebaseDatabase
        .getInstance("https://m-safiri-614b2-default-rtdb.firebaseio.com")
        .getReference("BusRoutes")

    // ───────────────── ROUTES ─────────────────

    private val _routes =
        MutableStateFlow<List<BusRoute>>(emptyList())

    val routes: StateFlow<List<BusRoute>> =
        _routes.asStateFlow()

    // ───────────────── UI STATE ─────────────────

    private val _uiState =
        MutableStateFlow<RouteUiState>(RouteUiState.Idle)

    val uiState: StateFlow<RouteUiState> =
        _uiState.asStateFlow()

    // ───────────────── FETCH ROUTES ─────────────────

    fun fetchRoutes() {

        _uiState.value = RouteUiState.Loading

        viewModelScope.launch {

            try {

                val snapshot = dbRef
                    .get()
                    .await()

                val routesList =
                    mutableListOf<BusRoute>()

                snapshot.children.forEach { child ->

                    val route =
                        child.getValue(BusRoute::class.java)

                    route?.let {
                        routesList.add(it)
                    }
                }

                _routes.value = routesList

                _uiState.value = RouteUiState.Success

            } catch (e: Exception) {

                _uiState.value = RouteUiState.Error(
                    e.message ?: "Failed to fetch routes"
                )
            }
        }
    }
}