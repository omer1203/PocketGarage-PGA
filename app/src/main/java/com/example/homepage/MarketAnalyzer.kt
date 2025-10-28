package com.example.homepage

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homepage.ui.theme.WhiteRedTheme
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleComparisonScreen(
    fetchMarketValues: (String, (JSONObject) -> Unit, (String) -> Unit) -> Unit,
    fetchOwnershipCost: (String, (JSONObject) -> Unit, (String) -> Unit) -> Unit
) {
    WhiteRedTheme { // Apply the WhiteRedTheme here
        var vin by remember { mutableStateOf("") }
        var vehicleName by remember { mutableStateOf<String?>(null) }
        var averageMarketValue by remember { mutableStateOf(0.0) }
        var totalMaintenanceCost by remember { mutableStateOf(0.0) }
        var projectedValueAfter5Years by remember { mutableStateOf(0.0) }
        var recommendation by remember { mutableStateOf<String?>(null) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var isLoading by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Vehicle Analysis",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary, // Dark red
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // VIN Input
            TextField(
                value = vin,
                onValueChange = { vin = it },
                label = { Text("Enter VIN") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = MaterialTheme.colorScheme.surface, // White
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary, // Dark red
                    focusedLabelColor = MaterialTheme.colorScheme.primary, // Dark red
                    cursorColor = MaterialTheme.colorScheme.primary // Dark red
                )
            )

            // Fetch Button
            Button(
                onClick = {
                    if (vin.length != 17) {
                        errorMessage = "Invalid VIN. A VIN must be 17 characters long."
                        return@Button
                    }

                    isLoading = true
                    vehicleName = null
                    averageMarketValue = 0.0
                    totalMaintenanceCost = 0.0
                    projectedValueAfter5Years = 0.0
                    recommendation = null
                    errorMessage = null

                    fetchMarketValues(
                        vin = vin,
                        onSuccess = { response ->
                            val marketPrices = response.optJSONObject("market_prices")
                            if (marketPrices != null) {
                                averageMarketValue = marketPrices.optDouble("average", 0.0)
                            } else {
                                errorMessage = "Market prices data unavailable."
                            }
                        },
                        onError = { error ->
                            errorMessage = error
                        }
                    )

                    fetchOwnershipCost(
                        vin = vin,
                        onSuccess = { response ->
                            vehicleName = response.optString("vehicle", "Unknown")
                            val maintenanceCosts = response.optJSONArray("maintenance_cost")
                            val depreciationCosts = response.optJSONArray("depreciation_cost")

                            if (maintenanceCosts != null && depreciationCosts != null) {
                                totalMaintenanceCost = (0 until maintenanceCosts.length()).sumOf {
                                    maintenanceCosts.optDouble(it, 0.0)
                                }

                                val totalDepreciation = (0 until minOf(4, depreciationCosts.length())).sumOf{
                                    depreciationCosts.optDouble(it, 0.0)
                                }
                                projectedValueAfter5Years = averageMarketValue - totalDepreciation

                                recommendation = if (totalMaintenanceCost > projectedValueAfter5Years) {
                                    "Recommendation: Consider purchasing a new vehicle."
                                } else {
                                    "Recommendation: Keep the current vehicle."
                                }
                            } else {
                                errorMessage = "Data unavailable."
                            }

                            isLoading = false
                        },
                        onError = { error ->
                            isLoading = false
                            errorMessage = error
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) // Dark red
            ) {
                Text("Analyze Vehicle", color = MaterialTheme.colorScheme.onPrimary) // White
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.primary // Dark red
                )
            }

            vehicleName?.let {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.LightGray) // Light gray background for the card
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Vehicle: $it",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground // Black
                        )
                        Text(
                            text = "Average Market Value: $${"%.2f".format(averageMarketValue)}",
                            color = MaterialTheme.colorScheme.onBackground // Black
                        )
                        Text(
                            text = "Total Maintenance Cost (5 Years): $${"%.2f".format(totalMaintenanceCost)}",
                            color = MaterialTheme.colorScheme.onBackground // Black
                        )
                        Text(
                            text = "Projected Value After 5 Years: $${"%.2f".format(projectedValueAfter5Years)}",
                            color = MaterialTheme.colorScheme.onBackground // Black
                        )
                        recommendation?.let { rec ->
                            Text(
                                text = rec,
                                color = if (totalMaintenanceCost > projectedValueAfter5Years) Color.Red else MaterialTheme.colorScheme.primary, // Dark red or red
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            errorMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp) // Red for errors
            }
        }
    }
}



fun fetchMarketValues(
    vin: String,
    onSuccess: (JSONObject) -> Unit,
    onError: (String) -> Unit
) {
    val client = OkHttpClient()
    val url = "https://vehicle-market-value.p.rapidapi.com/vmv?vin=$vin"

    val request = Request.Builder()
        .url(url)
        .get()
        .addHeader("x-rapidapi-key", "YOUR_RAPIDAPI_KEY_HERE") // Add your RapidAPI key
        .addHeader("x-rapidapi-host", "vehicle-market-value.p.rapidapi.com")
        .build()

    Thread {
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                if (!responseBody.isNullOrEmpty()) {
                    val json = JSONObject(responseBody)
                    onSuccess(json)
                } else {
                    onError("Empty response from server.")
                }
            } else {
                onError("HTTP Error ${response.code}")
            }
        } catch (e: Exception) {
            onError("Error: ${e.message}")
        }
    }.start()
}

fun fetchOwnershipCost(
    vin: String,
    onSuccess: (JSONObject) -> Unit,
    onError: (String) -> Unit
) {
    val client = OkHttpClient()
    val url = "https://vehicle-ownership-cost.p.rapidapi.com/voc?vin=$vin&state=ALL"

    val request = Request.Builder()
        .url(url)
        .get()
        .addHeader("x-rapidapi-key", "YOUR_RAPIDAPI_KEY_HERE") // Add your RapidAPI key
        .addHeader("x-rapidapi-host", "vehicle-ownership-cost.p.rapidapi.com")
        .build()

    Thread {
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                if (!responseBody.isNullOrEmpty()) {
                    val json = JSONObject(responseBody)
                    onSuccess(json)
                } else {
                    onError("Empty response from server.")
                }
            } else {
                onError("HTTP Error ${response.code}")
            }
        } catch (e: Exception) {
            onError("Error: ${e.message}")
        }
    }.start()
}