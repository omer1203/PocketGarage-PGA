package com.example.homepage

data class Vehicle(
    val id: Long = 0L,
    val make: String,
    val model: String,
    val year: Int,
    val color: String,
    val vin: String,
    val license: String?,
    val mileage: Int,
    val lastOilChange: String?,
    val lastATFChange: String?,
    val lastAirFilterChange: String?,
    val lastBrakeInspection: String?,
    val lastTireRotation: String?,
    val lastAnnualInspection: String?,
    var upcomingMaintenance: List<Pair<String, String>> = listOf()

) {
    val detail: String
        get() = "$year $make $model"
}
