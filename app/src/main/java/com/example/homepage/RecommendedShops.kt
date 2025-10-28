@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)

package com.example.homepage

import android.Manifest
import android.content.pm.PackageManager

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp


//data models
data class Place(
    val name: String,
    val address: String,
    val rating: Double,
    val phoneNumber: String?,
    val operatingHours: List<String>?
)

data class PlacesResponse(val results: List<PlaceResult>)
data class PlaceResult(
    val place_id: String,
    val name: String,
    val vicinity: String,
    val rating: Double
)

data class PlaceDetailsResponse(val result: PlaceDetails)
data class PlaceDetails(
    val formatted_phone_number: String?, // phone number for each shop
    val opening_hours: OpeningHours? // operating days+hours of the shops
)

data class OpeningHours(val weekday_text: List<String>?)

//retrofit API interface
interface PlacesApi {
    @GET("place/nearbysearch/json")
    suspend fun getNearbyPlaces(
        @Query("location") location: String,
        @Query("radius") radius: Int,
        @Query("type") type: String,
        @Query("key") apiKey: String
    ): PlacesResponse



    //to get further details such as phone number and operating days and hours
    @GET("place/details/json")
    suspend fun getPlaceDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String,
        @Query("key") apiKey: String
    ): PlaceDetailsResponse
}


//code to display shops in card format
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RecommendedShops() {
    val placesApi = Retrofit.Builder()
        .baseUrl("https://maps.googleapis.com/maps/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PlacesApi::class.java)


    val fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(LocalContext.current)
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)


    val context = LocalContext.current
    val places = remember { mutableStateListOf<Place>() }
    var userLocation by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(locationPermissionState.status)
    {

        if (locationPermissionState.status.isGranted) {
            loading = true

            try {
                val location = getLastKnownLocation(fusedLocationProviderClient, context)

                if (location != null) {
                    userLocation = "${location.latitude},${location.longitude}"
                    val apiKey = "YOUR_GOOGLE_PLACES_API_KEY_HERE" // Add your Google Places API key
                    val radius = 2000

                    val nearbyPlaces = placesApi.getNearbyPlaces(userLocation!!, radius, "car_repair", apiKey).results
                    for (place in nearbyPlaces) {
                        val details = placesApi.getPlaceDetails(
                            place.place_id,
                            "name,rating,formatted_phone_number,formatted_address,opening_hours",
                            apiKey).result
                        places.add(

                            Place(
                                name = place.name,
                                address = place.vicinity,
                                rating = place.rating,
                                phoneNumber = details.formatted_phone_number,
                                operatingHours = details.opening_hours?.weekday_text
                            )
                        )
                    }
                }
                else {
                    errorMessage = "Unable to retrieve location."
                }
            }
            catch (e: Exception) {
                errorMessage = "Failed to fetch shops: ${e.message}"
            }
            finally {
                loading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Recommended Shops",
                fontSize = 28.sp,
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF812928), //dark red
                textAlign = TextAlign.Center
            ) })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                !locationPermissionState.status.isGranted -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "Location access is required to find nearby shops.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))


                        Button(
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF693636),
                                contentColor = Color.White
                            ),
                            onClick = { locationPermissionState.launchPermissionRequest() }) {
                            Text(text = "Grant Permission")
                        }
                    }
                }


                loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        modifier = Modifier.padding(20.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(places)
                        { place -> ShopCard(shop = place) }
                    }
                }
            }
        }
    }
}

//list of shops display card
@Composable
fun ShopCard(shop: Place) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp) // Matches UI structure
    ) {

        Column(modifier = Modifier.padding(20.dp)) {

            //basic shop details
            Text(text = shop.name, style = MaterialTheme.typography.titleMedium, color = Color(0xFF693636))
            Text(text = "Address: ${shop.address}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Rating: ${shop.rating}", style = MaterialTheme.typography.bodySmall)

            //expanded card details
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Phone Number: ${shop.phoneNumber ?: "Not Available"}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Operating Hours:\n${shop.operatingHours?.joinToString("\n") ?: "Not Available"}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Hide Details",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF693636),
                    modifier = Modifier.clickable { expanded = false }
                )
            }

            else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "View Additional Details",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF693636),
                    modifier = Modifier.clickable { expanded = true }
                )
            }
        }
    }
}


//getting the user's last location
suspend fun getLastKnownLocation(fusedLocationProviderClient: FusedLocationProviderClient, context: android.content.Context): android.location.Location? {
    return try {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationProviderClient.lastLocation.await()
        }
        else {
            null
        }
    }
    catch (e: SecurityException) {
        null
    }
}

