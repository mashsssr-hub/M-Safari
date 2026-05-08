package com.jean.m_safari.ui.screens.busroute

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import com.jean.m_safari.data.BusRouteViewModel
import com.jean.m_safari.data.RouteUiState
import com.jean.m_safari.models.BusRoute

// ───────────────── COLORS ─────────────────

private val BrandTeal       = Color(0xFF00C9A7)
private val BrandTealLight  = Color(0xFF4DFFD8)

private val BrandDark       = Color(0xFF0A0E1A)
private val BrandMid        = Color(0xFF0F1729)
private val BrandCard       = Color(0xFF121F3D)

private val CardBgAlt       = Color(0xFF0E1F3A)

private val TextPrimary     = Color(0xFFF0F4FF)
private val TextSecondary   = Color(0xFF8A96B0)

private val FieldBg         = Color(0xFF162035)
private val FieldBorder     = Color(0xFF243358)

private val SubtleAccent    = Color(0xFF1A2E50)

private val ErrorRed        = Color(0xFFFF4D6D)

// ───────────────── GRADIENTS ─────────────────

private val backgroundGradient = Brush.linearGradient(
    listOf(
        BrandDark,
        BrandMid,
        BrandCard
    ),
    start = Offset(0f, 0f),
    end   = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

private val tealGradient = Brush.linearGradient(
    listOf(
        BrandTeal,
        BrandTealLight
    )
)

// ───────────────── SCREEN ─────────────────

@Composable
fun BusRouteScreen(
    navController: NavHostController,
    viewModel: BusRouteViewModel = viewModel()
) {

    var search by remember {
        mutableStateOf("")
    }

    var selectedRoute by remember {
        mutableStateOf<BusRoute?>(null)
    }

    val routes by viewModel.routes.collectAsState()

    val uiState by viewModel.uiState.collectAsState()

    // ───────────────── FETCH ROUTES ─────────────────

    LaunchedEffect(Unit) {

        viewModel.fetchRoutes()
    }

    // ───────────────── FILTER ROUTES ─────────────────

    val filtered = routes.filter {

        search.isBlank() ||

                it.from.contains(search, true) ||

                it.to.contains(search, true) ||

                it.operator.contains(search, true) ||

                it.number.contains(search, true)
    }

    // ───────────────── UI ─────────────────

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 20.dp)
        ) {

            // ───────────────── TOP BAR ─────────────────

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SubtleAccent)
                        .clickable {
                            navController.popBackStack()
                        }
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {

                    Text(
                        text = "Bus Routes",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${filtered.size} routes available",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ───────────────── SEARCH ─────────────────

            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                placeholder = {

                    Text(
                        "Search routes...",
                        color = TextSecondary
                    )
                },
                leadingIcon = {

                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {

                    if (search.isNotEmpty()) {

                        IconButton(
                            onClick = {
                                search = ""
                            }
                        ) {

                            Icon(
                                Icons.Default.Close,
                                contentDescription = null
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = FieldBg,
                    unfocusedContainerColor = FieldBg,

                    focusedBorderColor = BrandTeal,
                    unfocusedBorderColor = FieldBorder,

                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(Modifier.height(18.dp))

            // ───────────────── STATES ─────────────────

            when (uiState) {

                is RouteUiState.Loading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = BrandTeal
                        )
                    }
                }

                is RouteUiState.Error -> {

                    val error =
                        (uiState as RouteUiState.Error).message

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = error,
                            color = ErrorRed
                        )
                    }
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 20.dp,
                            vertical = 4.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            filtered,
                            key = { it.id }
                        ) { route ->

                            RouteListCard(
                                route = route,
                                selected = selectedRoute?.id == route.id,
                                onClick = {

                                    selectedRoute =
                                        if (selectedRoute?.id == route.id)
                                            null
                                        else
                                            route
                                }
                            )

                            AnimatedVisibility(
                                visible = selectedRoute?.id == route.id,
                                enter = fadeIn() +
                                        slideInVertically(
                                            initialOffsetY = { -20 }
                                        ),
                                exit = fadeOut() +
                                        slideOutVertically()
                            ) {

                                selectedRoute?.let {

                                    RouteMapCard(route = it)
                                }
                            }
                        }

                        item {

                            Spacer(
                                modifier = Modifier.height(40.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────── ROUTE CARD ─────────────────

@Composable
private fun RouteListCard(
    route: BusRoute,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                if (selected) 8.dp else 0.dp,
                RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected)
                    Color(0xFF0D2040)
                else
                    CardBgAlt
            )
            .clickable {
                onClick()
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ───────────────── ROUTE NUMBER ─────────────────

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected)
                            tealGradient
                        else
                            Brush.linearGradient(
                                listOf(
                                    SubtleAccent,
                                    SubtleAccent
                                )
                            )
                    )
            ) {

                Text(
                    text = route.number,
                    color =
                        if (selected)
                            BrandDark
                        else
                            BrandTeal,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    text = "${route.from} → ${route.to}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = route.operator,
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(4.dp))

                Row {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )

                        Spacer(Modifier.width(4.dp))

                        Text(
                            text = route.duration,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )

                        Spacer(Modifier.width(4.dp))

                        Text(
                            text = "${route.stops.size} stops",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {

            Text(
                text = "KSh ${route.fare}",
                color = BrandTeal,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text =
                    if (selected)
                        "Hide map"
                    else
                        "View map",
                color =
                    if (selected)
                        BrandTeal
                    else
                        TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

// ───────────────── MAP CARD ─────────────────

@Composable
private fun RouteMapCard(
    route: BusRoute
) {

    if (route.stops.isEmpty()) return

    val middleIndex =
        route.stops.size / 2

    val middleLocation =
        route.stops[middleIndex].toLatLng()

    val cameraPositionState =
        rememberCameraPositionState {

            position = CameraPosition.fromLatLngZoom(
                middleLocation,
                12f
            )
        }

    // ───────────────── FIT CAMERA ─────────────────

    LaunchedEffect(route.id) {

        val boundsBuilder =
            LatLngBounds.Builder()

        route.stops.forEach {

            boundsBuilder.include(
                it.toLatLng()
            )
        }

        val bounds = boundsBuilder.build()

        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngBounds(
                bounds,
                100
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0C1830))
    ) {

        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapStyleOptions =
                    MapStyleOptions(darkMapStyle)
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                mapToolbarEnabled = false
            )
        ) {

            // ───────────────── POLYLINE ─────────────────

            Polyline(
                points = route.stops.map {
                    it.toLatLng()
                },
                color = BrandTeal,
                width = 10f
            )

            // ───────────────── MARKERS ─────────────────

            route.stops.forEachIndexed { index, stop ->

                val isFirst = index == 0

                val isLast =
                    index == route.stops.lastIndex

                Marker(
                    state = MarkerState(
                        position = stop.toLatLng()
                    ),
                    title = stop.name,
                    icon = BitmapDescriptorFactory.defaultMarker(
                        when {

                            isFirst ->
                                BitmapDescriptorFactory.HUE_GREEN

                            isLast ->
                                BitmapDescriptorFactory.HUE_RED

                            else ->
                                BitmapDescriptorFactory.HUE_CYAN
                        }
                    )
                )
            }
        }
    }
}

// ───────────────── DARK MAP STYLE ─────────────────

private val darkMapStyle = """
[
  {
    "elementType": "geometry",
    "stylers": [
      {
        "color": "#0d1b2a"
      }
    ]
  }
]
""".trimIndent()

// ───────────────── PREVIEW ─────────────────

@Preview(showBackground = true)
@Composable
fun BusRoutePreview() {

    BusRouteScreen(
        navController = rememberNavController()
    )
}