package com.example.homepage

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homepage.ui.theme.WhiteRedTheme
import java.io.File

@Composable
fun AnnualMaintenanceScreen(databaseHelper: DatabaseHelper) {

    WhiteRedTheme {
        var selectedCar by remember { mutableStateOf("") }
        var selectedYear by remember { mutableStateOf("") }
        var carMaintenanceCost by remember { mutableStateOf(0.0) }
        var totalYearMaintenanceCost by remember { mutableStateOf(0.0) }
        var showExportDialog by remember { mutableStateOf(false) }

        var maintenanceRecords by remember {
            mutableStateOf(
                listOf(

                    MaintenanceRecord("Tire Rotation", "2023-05-05", 300.0, "INV003", "Honda Civic"),
                    MaintenanceRecord("Battery Replacement", "2023-07-20", 150.0, "INV004", "Acura TLX")
                )
            )
        }
        var showAddDialog by remember { mutableStateOf(false) }

        //val cars = databaseHelper.getAllVehicles().map { it.detail }

        val cars = listOf( "Honda Civic", "Acura TLX")
        val years = listOf("2024", "2023", "2022", "2021","2020","2019")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Ring Chart with Annual Cost in the Center
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp) // Ring size
            ) {
                RingChart(
                    percentage = if (totalYearMaintenanceCost > 0) (carMaintenanceCost / totalYearMaintenanceCost).toFloat() else 0f,
                    totalCost = carMaintenanceCost,
                    totalYearCost = totalYearMaintenanceCost
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            DropdownMenuBox(
                label = "Select Car",
                options = cars,
                selectedOption = selectedCar,
                onOptionSelected = { selectedCar = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownMenuBox(
                label = "Select Year",
                options = years,
                selectedOption = selectedYear,
                onOptionSelected = { selectedYear = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (selectedCar.isNotBlank() && selectedYear.isNotBlank()) {
                        carMaintenanceCost = calculateAnnualCost(selectedYear, maintenanceRecords, selectedCar)
                        totalYearMaintenanceCost = calculateTotalYearMaintenanceCost(selectedYear, maintenanceRecords)
                    } else {
                        carMaintenanceCost = 0.0
                        totalYearMaintenanceCost = 0.0
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Show Annual Cost")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Maintenance")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    println("Exporting maintenance records...")
                    showExportDialog = true

                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Export Maintenance Records")
            }
            if (showExportDialog) {
                AlertDialog(
                    onDismissRequest = { showExportDialog = false },
                    title = { Text("Export Success") },
                    text = { Text("A file of your maintenances has been sent to your email.") },
                    confirmButton = {
                        Button(onClick = { showExportDialog = false }) {
                            Text("OK")
                        }
                    }
                )
            }


            // Add Maintenance Dialog
            if (showAddDialog) {
                AddMaintenanceDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { newRecord, pdfPath ->
                        maintenanceRecords = maintenanceRecords + newRecord
                        println("PDF Path: $pdfPath") // Handle the uploaded PDF path
                        showAddDialog = false
                    },
                    selectedCar = selectedCar
                )
            }
        }
    }
}

@Composable
fun RingChart(percentage: Float, totalCost: Double, totalYearCost: Double) {
    val strokeWidth = 40f
    val ringColor = MaterialTheme.colorScheme.primary
    val backgroundRingColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = Modifier.size(200.dp)) {
        val radius = size.minDimension / 2 - strokeWidth / 2
        val center = Offset(size.width / 2, size.height / 2)

        // Background Ring (Gray)
        drawCircle(
            color = backgroundRingColor,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        // Foreground Ring (Colored)
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = percentage * 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            topLeft = Offset(center.x - radius, center.y - radius)
        )

        // Draw Cost in the Center
        drawContext.canvas.nativeCanvas.apply {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 50f
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
            }
            drawText(
                "$${totalCost.toInt()} / $${totalYearCost.toInt()}",
                center.x,
                center.y + textPaint.textSize / 3, // Adjust for text alignment
                textPaint
            )
        }
    }
}

@Composable
fun AddMaintenanceDialog(
    onDismiss: () -> Unit,
    onSave: (MaintenanceRecord, String) -> Unit, // Added PDF file path parameter
    selectedCar: String
) {
    var service by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var invoice by remember { mutableStateOf("") }
    var pdfPath by remember { mutableStateOf("") } // To store the selected PDF path

    val context = LocalContext.current
    val pdfPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val filePath = getFilePathFromUri(context, it)
            if (filePath != null) {
                pdfPath = filePath
            }
        }
    }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Add Maintenance Record") },
        text = {
            Column {
                OutlinedTextField(
                    value = service,
                    onValueChange = { service = it },
                    label = { Text("Service") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    label = { Text("Cost") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = invoice,
                    onValueChange = { invoice = it },
                    label = { Text("Invoice Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // PDF Upload Section
                Text(
                    text = if (pdfPath.isEmpty()) "No file selected" else "Selected: $pdfPath",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) }, // Launch PDF picker
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Upload PDF")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (service.isNotBlank() && date.isNotBlank() && cost.isNotBlank() && invoice.isNotBlank() && selectedCar.isNotBlank() && pdfPath.isNotBlank()) {
                        onSave(
                            MaintenanceRecord(
                                service = service,
                                date = date,
                                cost = cost.toDoubleOrNull() ?: 0.0,
                                invoice = invoice,
                                car = selectedCar
                            ),
                            pdfPath // Pass the PDF file path
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    )
}

fun getFilePathFromUri(context: Context, uri: Uri): String? {
    val contentResolver = context.contentResolver
    val fileName = uri.lastPathSegment?.split("/")?.lastOrNull()
    val inputStream = contentResolver.openInputStream(uri)
    val tempFile = File(context.cacheDir, fileName ?: "temp_file.pdf")

    inputStream?.use { input ->
        tempFile.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    return tempFile.absolutePath
}

data class MaintenanceRecord(
    val service: String,
    val date: String,
    val cost: Double,
    val invoice: String,
    val car: String
)

@Composable
fun DropdownMenuBox(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Text(
                text = if (selectedOption.isBlank()) label else selectedOption,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun calculateAnnualCost(year: String, records: List<MaintenanceRecord>, car: String): Double {
    return records
        .filter { it.date.startsWith(year) && it.car == car }
        .sumOf { it.cost }
}

fun calculateTotalYearMaintenanceCost(year: String, records: List<MaintenanceRecord>): Double {
    return records
        .filter { it.date.startsWith(year) }
        .sumOf { it.cost }
}
