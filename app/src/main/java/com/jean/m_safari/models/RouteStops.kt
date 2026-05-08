package com.jean.m_safari.models

import com.google.android.gms.maps.model.LatLng

data class RouteStop(

    val name: String = "",

    val latitude: Double = 0.0,

    val longitude: Double = 0.0
) {

    fun toLatLng(): LatLng {
        return LatLng(latitude, longitude)
    }
}