package com.example.homepage

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

fun fetchMarketValue(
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
            val responseBody = response.body?.string()
            if (response.isSuccessful) {
                if (!responseBody.isNullOrEmpty()) {
                    Log.d("FULL_RESPONSE", responseBody)
                    val json = JSONObject(responseBody)
                    onSuccess(json)
                } else {
                    onError("Empty response from server.")
                }
            } else {
                val errorBody = response.body?.string()
                Log.e("API_ERROR", errorBody ?: "Unknown error")
                onError("HTTP Error ${response.code}: ${errorBody ?: "No response body"}")
            }
        } catch (e: Exception) {
            Log.e("API_EXCEPTION", e.message ?: "Unknown exception")
            onError("Error: ${e.message}")
        }
    }.start()
}
