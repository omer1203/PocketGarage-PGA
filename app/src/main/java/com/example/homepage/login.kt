package com.example.homepage

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

import com.example.homepage.DatabaseHelper
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation


@Composable
fun LoginScreen(navController: NavController, databaseHelper: DatabaseHelper) {
    val context = LocalContext.current
    val userID = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }

    val userIDError = remember { mutableStateOf(false) }
    val passwordError = remember { mutableStateOf(false) }
    val existsPopUp = remember { mutableStateOf(false) }
    val forgotPasswordDialog = remember { mutableStateOf(false) }
    val newPasswordDialog = remember { mutableStateOf(false) }
    val incorrectLogin = remember { mutableStateOf(false) } // to handle incorrect login


    val securityQuestion = remember { mutableStateOf("") }
    val securityAnswer = remember { mutableStateOf("") }
    val answerError = remember { mutableStateOf(false) }

    val answerErrorMessage = remember { mutableStateOf("") }

    val newPassword = remember { mutableStateOf("") }
    val confirmPassword = remember { mutableStateOf("") }
    val hasAttemptedAnswer = remember { mutableStateOf(false) } // Tracks if the user has attempted to answer

    val colorList = listOf(Color(0xFF470404), Color(0x6F1F1F)) // color list for the gradient in the background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = linearGradient(
                    isVerticalGradient = true,
                    colors = colorList
                )

            )
    ) {
        /*Box(
            modifier = Modifier
                .padding(7.dp)
                .clip(RoundedCornerShape(20.dp))
                .shadow(elevation = 6.dp)
        ) {*/
        Box( // this box is to show the wave design, with a padding
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f)
                .padding(20.dp)

        ) {
            TopDesign()
        }
        Column(// create a column to display the registration form
            verticalArrangement = Arrangement.Center, // ensuring everything is centered vertically
            horizontalAlignment = Alignment.CenterHorizontally,// and horizontally
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp)) // rounded edge for cleaner look
                .padding(40.dp) // padding also for better design
        ) {

            Image(
                painter = painterResource(id = R.drawable.appicon), // Replace with your logo resource
                contentDescription = "Pocket Garage Logo",
                modifier = Modifier
                    .height(125.dp)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shadow(40.dp)

            )
            Text(
                text = "Pocket Garage",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Spacer(modifier = Modifier.height(15.dp))

            Text( // header for registration
                text = "Login",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(10.dp))
            CreateOutText(
                value = userID,
                keyboardTyping = KeyboardType.Text,
                text = "UserID",
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth(),
                iserror = userIDError.value
            )
            Spacer(modifier = Modifier.height(2.dp))
            CreateOutText(
                value = password,
                keyboardTyping = KeyboardType.Password,
                text = "Your Password",
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth(),
                iserror = passwordError.value,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF693636),
                    contentColor = Color.White
                ),
                onClick = {
                    //check for empty fields
                    userIDError.value = userID.value.isBlank()
                    passwordError.value = password.value.isBlank()

                    // if there are values
                    if (!userIDError.value && !passwordError.value) {
                        val user = validateLogin(userID.value, password.value, databaseHelper)//validate it by checking through the database if it exists
                        if (user != null) {
                            navController.navigate("home/${user.userId}") {
                                popUpTo("login") {inclusive = true}
                            } // go to the home screen if login successful
                        }
                        else {
                            incorrectLogin.value = true
                            existsPopUp.value = true //if the login fails
                        }
                    }
                }
            ) {
                Text("Login")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Forgot Password?",
                color = Color.Blue,
                modifier = Modifier.clickable {

                    resetForgotPasswordStates(
                        userID,
                        securityQuestion,
                        securityAnswer,
                        answerError,
                        answerErrorMessage,
                        forgotPasswordDialog,
                        newPasswordDialog
                    )
                }
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Option to go to register if user has not yet registered
            Text(
                text = "Not registered? Click here to register.",
                color = Color.Red,
                modifier = Modifier.clickable {
                    navController.navigate("registration") // go to registration screen
                }
            )

        }

    }

    // Forgot Password Dialog
    if (forgotPasswordDialog.value) {
        AlertDialog(
            onDismissRequest = { forgotPasswordDialog.value = false },
            title = { Text("Forgot Password") },
            text = {
                Column {
                    CreateOutText(
                        value = userID,
                        keyboardTyping = KeyboardType.Text,
                        text = "UserID",
                        modifier = Modifier.fillMaxWidth(),
                        iserror = userIDError.value
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (securityQuestion.value.isNotBlank()) {
                        Text(text = "Security Question: ${securityQuestion.value}")
                        Spacer(modifier = Modifier.height(10.dp))

                        CreateOutText(
                            value = securityAnswer,
                            keyboardTyping = KeyboardType.Text,
                            text = "Your Answer",
                            modifier = Modifier.fillMaxWidth(),
                            iserror = hasAttemptedAnswer.value && answerError.value
                        )

                        if (hasAttemptedAnswer.value && answerError.value) {
                            Text(
                                text = answerErrorMessage.value,
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = {
                    val user = databaseHelper.getUserByUserId(userID.value)
                    if (user != null) {
                        securityQuestion.value = user.securityQuestion
                        hasAttemptedAnswer.value = true // User attempted to answer

                        if (securityAnswer.value.equals(user.securityAnswer, ignoreCase = true)) {
                            forgotPasswordDialog.value = false
                            newPasswordDialog.value = true
                            hasAttemptedAnswer.value = false // Reset for future use
                        } else {
                            answerError.value = true
                            answerErrorMessage.value = "Security answer is incorrect. Please try again."
                        }
                    } else {
                        userIDError.value = true
                    }
                }) {
                    Text("Validate")
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = { forgotPasswordDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // New Password Dialog
    if (newPasswordDialog.value) {
        AlertDialog(
            onDismissRequest = { newPasswordDialog.value = false },
            title = { Text("Set New Password") },
            text = {
                Column {
                    CreateOutText(
                        value = newPassword,
                        keyboardTyping = KeyboardType.Password,
                        text = "New Password",
                        modifier = Modifier.fillMaxWidth(),
                        iserror = newPassword.value.isBlank()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    CreateOutText(
                        value = confirmPassword,
                        keyboardTyping = KeyboardType.Password,
                        text = "Confirm Password",
                        modifier = Modifier.fillMaxWidth(),
                        iserror = confirmPassword.value != newPassword.value
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = {
                    if (newPassword.value == confirmPassword.value && newPassword.value.isNotBlank()) {
                        databaseHelper.updateUserPassword(userID.value, newPassword.value)
                        Toast.makeText(context, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                        newPasswordDialog.value = false
                    } else {
                        Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Update")
                }
            },
            dismissButton = {
                Button(onClick = { newPasswordDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (incorrectLogin.value) {
        AlertDialog(
            onDismissRequest = { incorrectLogin.value = false },
            title = { Text("Login Failed") },
            text = { Text("The login information you provided is incorrect.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = {
                        incorrectLogin.value = false
                        navController.navigate("registration")
                    }
                ) {
                    Text("Register")
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF693636),
                        contentColor = Color.White
                    ),
                    onClick = { incorrectLogin.value = false } // to retry
                ) {
                    Text("Try Again")
                }

            }
        )
    }

}

fun resetForgotPasswordStates(
    userID: MutableState<String>,
    securityQuestion: MutableState<String>,
    securityAnswer: MutableState<String>,
    answerError: MutableState<Boolean>,
    answerErrorMessage: MutableState<String>,
    forgotPasswordDialog: MutableState<Boolean>,
    newPasswordDialog: MutableState<Boolean>
) {
    userID.value = ""
    securityQuestion.value = ""
    securityAnswer.value = ""
    answerError.value = false
    answerErrorMessage.value = ""
    forgotPasswordDialog.value = true
    newPasswordDialog.value = false
}

//Validating Login, will check with the database here and return if matches or not
fun validateLogin(userID: String, password: String, databaseHelper: DatabaseHelper): User? {

    //database query using userID as the primary key to check if it exists
    //check if same user password is correct
    val user = databaseHelper.getUserByUserId(userID)

    return if (user != null && user.password == password) {
        user // Return the User object
    } else {
        null // Return null if authentication fails
    }
}





//Function to Preview the login page
@Preview(showBackground = true)
@Composable
fun PreviewLoginScreen() {
    MaterialTheme {
        val placeHolderDatabaseHelper = DatabaseHelper(LocalContext.current)
        LoginScreen(navController = rememberNavController(), databaseHelper = placeHolderDatabaseHelper)
    }
}