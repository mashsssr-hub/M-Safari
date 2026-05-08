package com.jean.m_safari.models

data class BusRoute(

    val id: Int = 0,

    val number: String = "",

    val from: String = "",

    val to: String = "",

    val fare: Int = 0,

    val operator: String = "",

    val duration: String = "",

    val stops: List<RouteStop> = emptyList()
)