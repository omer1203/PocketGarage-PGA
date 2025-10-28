package com.example.homepage

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.homepage.DatabaseHelper
import com.example.homepage.Vehicle

@Composable
fun EditVehicleScreen(
    navController: NavController,
    databaseHelper: DatabaseHelper,
    vehicleId: String
) {
    val context = LocalContext.current

    // Retrieve the existing vehicle details using vehicleId
    val vehicle = databaseHelper.getVehicleById(vehicleId)

    if (vehicle == null) {
        Toast.makeText(context, "Vehicle not found.", Toast.LENGTH_SHORT).show()
        // Navigate back if the vehicle is not found
        navController.navigateUp()
        return
    }

    // Declare state variables for input fields, initialized with existing values
    var make by remember { mutableStateOf(vehicle.make) }
    var model by remember { mutableStateOf(vehicle.model) }
    var year by remember { mutableStateOf(vehicle.year.toString()) }
    var color by remember { mutableStateOf(vehicle.color) }
    var vin by remember { mutableStateOf(vehicle.vin) }
    var license by remember { mutableStateOf(vehicle.license) }
    var mileage by remember { mutableStateOf(vehicle.mileage.toString()) }
    var lastOilChange by remember { mutableStateOf(vehicle.lastOilChange ?: "") }
    var lastATFChange by remember { mutableStateOf(vehicle.lastATFChange ?: "") }
    var lastAirFilterChange by remember { mutableStateOf(vehicle.lastAirFilterChange ?: "") }
    var lastBrakeInspection by remember { mutableStateOf(vehicle.lastBrakeInspection ?: "") }
    var lastTireRotation by remember { mutableStateOf(vehicle.lastTireRotation ?: "") }
    var lastAnnualInspection by remember { mutableStateOf(vehicle.lastAnnualInspection ?: "") }

    var makeError by remember { mutableStateOf(false) }
    var modelError by remember { mutableStateOf(false) }
    var yearError by remember { mutableStateOf(false) }
    var colorError by remember { mutableStateOf(false) }
    var vinError by remember { mutableStateOf(false) }
    var mileageError by remember { mutableStateOf(false) }
    var lastOilChangeError by remember { mutableStateOf(false) }
    var lastATFChangeError by remember { mutableStateOf(false) }
    var lastAirFilterChangeError by remember { mutableStateOf(false) }
    var lastBrakeInspectionError by remember { mutableStateOf(false) }
    var lastTireRotationError by remember { mutableStateOf(false) }
    var lastAnnualInspectionError by remember { mutableStateOf(false) }

    fun isValidDate(date: String): Boolean {
        return date.matches(Regex("""\d{4}-\d{2}-\d{2}"""))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Edit Vehicle",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = make,
            onValueChange = { make = it },
            label = { Text("Make") },
            isError = makeError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Model") },
            isError = modelError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = year,
            onValueChange = { year = it },
            label = { Text("Year") },
            isError = yearError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = color,
            onValueChange = { color = it },
            label = { Text("Color") },
            isError = colorError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = vin,
            onValueChange = { vin = it },
            label = { Text("VIN") },
            isError = vinError,
            modifier = Modifier.fillMaxWidth()
        )

        license?.let {
            OutlinedTextField(
                value = it,
                onValueChange = { license = it },
                label = { Text("License Plate") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = mileage,
            onValueChange = { mileage = it },
            label = { Text("Mileage") },
            isError = mileageError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastOilChange,
            onValueChange = { lastOilChange = it },
            label = { Text("Last Oil Change (YYYY-MM-DD)") },
            isError = lastOilChangeError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastATFChange,
            onValueChange = { lastATFChange = it },
            label = { Text("Last ATF Change (YYYY-MM-DD)") },
            isError = lastATFChangeError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastAirFilterChange,
            onValueChange = { lastAirFilterChange = it },
            label = { Text("Last Air Filter Change (YYYY-MM-DD)") },
            isError = lastAirFilterChangeError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastBrakeInspection,
            onValueChange = { lastBrakeInspection = it },
            label = { Text("Last Brake Inspection (YYYY-MM-DD)") },
            isError = lastBrakeInspectionError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastTireRotation,
            onValueChange = { lastTireRotation = it },
            label = { Text("Last Tire Rotation (YYYY-MM-DD)") },
            isError = lastTireRotationError,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lastAnnualInspection,
            onValueChange = { lastAnnualInspection = it },
            label = { Text("Last Annual Inspection (YYYY-MM-DD)") },
            isError = lastAnnualInspectionError,
            modifier = Modifier.fillMaxWidth()
        )

        // Button to save the updated vehicle details
        Button(
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF693636),
                contentColor = Color.White
            ),
            onClick = {
                // Validate inputs
                makeError = make.isBlank()
                modelError = model.isBlank()
                yearError = year.isBlank() || year.toIntOrNull() == null
                colorError = color.isBlank()
                vinError = vin.isBlank()
                mileageError = mileage.isBlank() || mileage.toIntOrNull() == null

                lastOilChangeError = lastOilChange.isNotBlank() && !isValidDate(lastOilChange)
                lastATFChangeError = lastATFChange.isNotBlank() && !isValidDate(lastATFChange)
                lastAirFilterChangeError = lastAirFilterChange.isNotBlank() && !isValidDate(lastAirFilterChange)
                lastBrakeInspectionError = lastBrakeInspection.isNotBlank() && !isValidDate(lastBrakeInspection)
                lastTireRotationError = lastTireRotation.isNotBlank() && !isValidDate(lastTireRotation)
                lastAnnualInspectionError = lastAnnualInspection.isNotBlank() && !isValidDate(lastAnnualInspection)


                if (!makeError && !modelError && !yearError && !colorError && !vinError
                    && !mileageError && !lastOilChangeError && !lastATFChangeError && !lastAirFilterChangeError
                    && !lastBrakeInspectionError && !lastTireRotationError && !lastAnnualInspectionError) {
                    val updatedVehicle = Vehicle(
                        id = vehicle.id, // Preserve the ID for update
                        make = make,
                        model = model,
                        year = year.toInt(),
                        color = color,
                        vin = vin,
                        license = license?.ifBlank { null },
                        mileage = mileage.toInt(),
                        lastOilChange = lastOilChange.ifBlank { null },
                        lastATFChange = lastATFChange.ifBlank { null },
                        lastAirFilterChange = lastAirFilterChange.ifBlank { null },
                        lastBrakeInspection = lastBrakeInspection.ifBlank { null },
                        lastTireRotation = lastTireRotation.ifBlank { null },
                        lastAnnualInspection = lastAnnualInspection.ifBlank { null }
                    )

                    val result = databaseHelper.updateVehicle(updatedVehicle)

                    if (result > 0) {
                        // Navigate back to the vehicle list screen after successful update
                        navController.navigate("myVehicles/{userId}") {
                            popUpTo("editVehicle/{vehicleId}") { inclusive = true }
                        }
                    } else {
                        Toast.makeText(context, "Error updating vehicle. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Changes")
        }

        // Button to return to the previous screen
        Button(
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF693636),
                contentColor = Color.White
            ),
            onClick = {
                navController.navigateUp()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Cancel")
        }
    }
}