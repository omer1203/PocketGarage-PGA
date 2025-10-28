package com.example.homepage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun MyVehiclesScreen(
    navController: NavController,
    databaseHelper: DatabaseHelper,
    userId: String,
    vehicles: List<Vehicle>
) {
    val vehicleList = remember { mutableStateListOf(*vehicles.toTypedArray()) }

    if (vehicleList.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            // Title
            Row(
                modifier = Modifier
                    .fillMaxWidth(),  // Make sure the row takes up full width
                horizontalArrangement = Arrangement.SpaceBetween,  // Space between text and button
                verticalAlignment = Alignment.CenterVertically  // Align items vertically centered
            ) {
                // Title
                Text(
                    text = "My Vehicles",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF812928)
                )

                // Add Vehicle button
                IconButton(
                    onClick = {
                        navController.navigate("addVehicles/{userId}")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Vehicle",
                        modifier = Modifier.size(32.dp) // Set icon size
                    )
                }
            }

            Text(
                text = "No vehicles added yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Row to display the title and button on the same line
            Row(
                modifier = Modifier
                    .fillMaxWidth(),  // Make sure the row takes up full width
                horizontalArrangement = Arrangement.SpaceBetween,  // Space between text and button
                verticalAlignment = Alignment.CenterVertically  // Align items vertically centered
            ) {
                // Title
                Text(
                    text = "My Vehicles",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp) // Padding between title and other content
                )

                // Add Vehicle button
                IconButton(
                    onClick = {
                        navController.navigate("addVehicles/{userId}")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Vehicle",
                        modifier = Modifier.size(32.dp) // Set icon size
                    )
                }
            }


            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(vehicleList) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onClick = {
                            navController.navigate("vehicleDetail/${vehicle.id}")
                        },
                        onDelete = { vehicleToDelete ->
                            // Delete the vehicle from the database
                            databaseHelper.deleteVehicle(vehicleToDelete)

                            // Update the list of vehicles after deletion
                            vehicleList.remove(vehicleToDelete)
                        },
                        onEdit = { vehicleToEdit ->
                            // Navigate to the Edit Vehicle screen
                            navController.navigate("editVehicles/${vehicleToEdit.id}")
                        }
                    )
                }
            }
        }}
}

@Composable
fun VehicleCard(vehicle: Vehicle, onClick: () -> Unit, onDelete: (Vehicle) -> Unit, onEdit: (Vehicle) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }  // Track whether the card is expanded

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),  // Click on card to navigate
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {

            Text(
                text = vehicle.detail,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )


            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),  // Add space between the icons
                verticalAlignment = Alignment.CenterVertically,  // Align icons vertically
                modifier = Modifier.padding(top = 8.dp)  // Add padding from vehicle detail text
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                    contentDescription = "Expand/Collapse",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { isExpanded = !isExpanded }
                )

                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit Vehicle",
                    modifier = Modifier
                        .size(24.dp)  // Set a fixed size for the edit icon
                        .clickable {

                            onEdit(vehicle)
                        }
                )

                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete Vehicle",
                    modifier = Modifier
                        .size(24.dp)  // Set a fixed size for the delete icon
                        .clickable {
                            // Perform delete action here
                            onDelete(vehicle)
                        }
                )
            }

            // If expanded, show all the vehicle attributes
            if (isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Color: ${vehicle.color} ", style = MaterialTheme.typography.bodyMedium)
                Text(text = "VIN: ${vehicle.vin} ", style = MaterialTheme.typography.bodyMedium)
                Text(text = "License Plate: ${vehicle.license}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Mileage: ${vehicle.mileage} ", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last Oil Change: ${vehicle.lastOilChange ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last ATF Change: ${vehicle.lastATFChange ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last Air Filter Change: ${vehicle.lastAirFilterChange ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last Brake Inspection: ${vehicle.lastBrakeInspection ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last Tire Rotation: ${vehicle.lastTireRotation ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Last Annual Inspection: ${vehicle.lastAnnualInspection ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}