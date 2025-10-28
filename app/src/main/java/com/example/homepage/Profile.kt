package com.example.homepage

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun ProfileScreen(
    navController: NavController,
    databaseHelper: DatabaseHelper,
    userId: String
) {
    val context = LocalContext.current
    var user by remember { mutableStateOf<User?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var isChangingPassword by remember { mutableStateOf(false) }

    // Load user data from the database
    LaunchedEffect(userId) {
        user = databaseHelper.getUserProfile(userId)
    }

    if (user == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // States for each field
        var firstName by remember { mutableStateOf(user!!.firstName) }
        var lastName by remember { mutableStateOf(user!!.lastName) }
        var email by remember { mutableStateOf(user!!.email) }
        var phone by remember { mutableStateOf(user!!.phone) }
        val userIdField = user!!.userId // User ID remains constant
        var zipCode by remember { mutableStateOf(user!!.zipCode) } // Zip code state
        var dlExpirationDate by remember { mutableStateOf(user!!.dlExpirationDate) }

        // Password fields
        var currentPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var confirmNewPassword by remember { mutableStateOf("") }

        // Get the initials
        val initials = getInitials(firstName, lastName)

        // Optional zip code validation
        val isZipCodeValid = zipCode.isBlank() || zipCode.matches(Regex("^[0-9]{5}(?:-[0-9]{4})?$"))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // Make the content scrollable
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally // Center items horizontally
            ) {
                // Avatar at the top
                Avatar(initials = initials)

                Text(text = "Profile", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF812928))

                // Profile Information Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // First Name
                        OutlinedTextField(
                            label = { Text("First Name") },
                            value = firstName,
                            onValueChange = { firstName = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword // Disable when changing password
                        )

                        // Last Name
                        OutlinedTextField(
                            label = { Text("Last Name") },
                            value = lastName,
                            onValueChange = { lastName = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword
                        )

                        // Email
                        OutlinedTextField(
                            label = { Text("Email") },
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword
                        )

                        // Phone
                        OutlinedTextField(
                            label = { Text("Phone") },
                            value = phone,
                            onValueChange = { phone = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword
                        )

                        // User ID (Non-editable)
                        OutlinedTextField(
                            label = { Text("User ID") },
                            value = userIdField,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false // Always non-editable
                        )

                        // Zip Code (Optional)
                        OutlinedTextField(
                            label = { Text("Zip Code (Optional)") },
                            value = zipCode,
                            onValueChange = { zipCode = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword
                        )

                        // Show validation message if zip code is invalid
                        if (!isZipCodeValid && isEditing && !isChangingPassword) {
                            Text(
                                text = "Please enter a valid zip code.",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // DL Expiration Date (Optional)
                        OutlinedTextField(
                            label = { Text("DL Expiration Date (Optional)") },
                            value = dlExpirationDate,
                            onValueChange = { dlExpirationDate = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isEditing && !isChangingPassword
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    isChangingPassword -> {
                        // Password Change Section
                        PasswordChangeSection(
                            currentPassword = currentPassword,
                            onCurrentPasswordChange = { currentPassword = it },
                            newPassword = newPassword,
                            onNewPasswordChange = { newPassword = it },
                            confirmNewPassword = confirmNewPassword,
                            onConfirmNewPasswordChange = { confirmNewPassword = it },
                            onSave = {
                                // Validate current password
                                if (currentPassword != user!!.password) {
                                    Toast.makeText(context, "Current password is incorrect.", Toast.LENGTH_SHORT).show()
                                    return@PasswordChangeSection
                                }

                                // Validate new password
                                if (newPassword != confirmNewPassword) {
                                    Toast.makeText(context, "New passwords do not match.", Toast.LENGTH_SHORT).show()
                                    return@PasswordChangeSection
                                }

                                if (!isPasswordValid(newPassword)) {
                                    Toast.makeText(
                                        context,
                                        "Password must be at least 8 characters and include a number and special character.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@PasswordChangeSection
                                }

                                // Update password
                                val updatedUser = user!!.copy(
                                    password = newPassword
                                )
                                val result = databaseHelper.updateUserProfile(updatedUser)
                                if (result > 0) {
                                    Toast.makeText(context, "Password Updated!", Toast.LENGTH_SHORT).show()
                                    user = updatedUser // Update the user state
                                    isChangingPassword = false // Exit password change mode
                                    // Clear password fields
                                    currentPassword = ""
                                    newPassword = ""
                                    confirmNewPassword = ""
                                } else {
                                    Toast.makeText(context, "Failed to update password.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onCancel = {
                                // Cancel password change
                                isChangingPassword = false
                                // Clear password fields
                                currentPassword = ""
                                newPassword = ""
                                confirmNewPassword = ""
                            }
                        )
                    }
                    else -> {
                        if (isEditing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF693636),
                                        contentColor = Color.White
                                    ),
                                    onClick = {
                                        if (!isZipCodeValid) {
                                            Toast.makeText(context, "Please enter a valid zip code.", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        val updatedUser = user!!.copy(
                                            firstName = firstName,
                                            lastName = lastName,
                                            email = email,
                                            phone = phone,
                                            zipCode = zipCode,
                                            dlExpirationDate = dlExpirationDate
                                        )
                                        val result = databaseHelper.updateUserProfile(updatedUser)
                                        if (result > 0) {
                                            Toast.makeText(context, "Profile Updated!", Toast.LENGTH_SHORT).show()
                                            user = updatedUser // Update the user state
                                            isEditing = false // Exit edit mode
                                        } else {
                                            Toast.makeText(context, "Failed to update profile.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "Save Changes")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF693636),
                                        contentColor = Color.White
                                    ),
                                    onClick = {
                                        // Cancel editing
                                        isEditing = false
                                        // Revert changes
                                        firstName = user!!.firstName
                                        lastName = user!!.lastName
                                        email = user!!.email
                                        phone = user!!.phone
                                        zipCode = user!!.zipCode
                                        dlExpirationDate = user!!.dlExpirationDate
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "Cancel")
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF693636),
                                        contentColor = Color.White
                                    ),
                                    onClick = {
                                        isEditing = true // Enter edit mode
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = "Edit Profile")
                                }

                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF693636),
                                        contentColor = Color.White
                                    ),
                                    onClick = {
                                        isChangingPassword = true // Show password change fields
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = "Change Password")
                                }
                            }
                        }
                    }
                }

                // Return to Home Button
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = {
                        navController.navigate("home/$userId") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Return to Home")
                }
            }
        }
    }
}

@Composable
fun PasswordChangeSection(
    currentPassword: String,
    onCurrentPasswordChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmNewPassword: String,
    onConfirmNewPasswordChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Change Password", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))

            // Current Password
            OutlinedTextField(
                label = { Text("Current Password") },
                value = currentPassword,
                onValueChange = onCurrentPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            // New Password
            OutlinedTextField(
                label = { Text("New Password") },
                value = newPassword,
                onValueChange = onNewPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            // Confirm New Password
            OutlinedTextField(
                label = { Text("Confirm New Password") },
                value = confirmNewPassword,
                onValueChange = onConfirmNewPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save and Cancel Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Save Password")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Cancel")
                }
            }
        }
    }
}

@Composable
fun Avatar(initials: String) {
    Box(
        modifier = Modifier
            .size(100.dp) // Set the size of the avatar
            .clip(CircleShape)
            .background(color = Color(0xFF812928)), // Set background color
        contentAlignment = Alignment.Center // Center the content
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.headlineLarge.copy(color = Color.White) // Text style and color
        )
    }
}

// Function to get initials from first and last name
fun getInitials(firstName: String, lastName: String): String {
    val firstInitial = firstName.trim().firstOrNull()?.uppercaseChar() ?: ""
    val lastInitial = lastName.trim().firstOrNull()?.uppercaseChar() ?: ""
    return "$firstInitial$lastInitial".ifBlank { "?" } // Show "?" if no initials
}

// Function to validate password
fun isPasswordValid(password: String): Boolean {
    val passwordPattern = Regex("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#\$%^&+=]).{8,}\$")
    return password.matches(passwordPattern)
}
