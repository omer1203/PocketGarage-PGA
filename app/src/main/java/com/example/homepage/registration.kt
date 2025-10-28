//REGISTRATION SCREEN - Omer

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.homepage


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


// function that creates the weave design for the upper half in the background
@Composable
fun TopDesign() { // one half of the screen design, the wavy design
    Box(
        modifier = Modifier // ensure that the entire screen is filled
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Image(
            painter = painterResource(id = R.drawable.wave), // get the image from the wave.xml
            contentDescription = "Top Design",
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop
        )

    }
}

// function that gives the gradient colored background
@Composable
fun linearGradient(
    isVerticalGradient: Boolean,
    colors: List<Color>
): Brush {
    val endOffset = if (isVerticalGradient) {
        Offset(0f, Float.POSITIVE_INFINITY)
    } else {
        Offset(Float.POSITIVE_INFINITY, 0f)
    }
    return Brush.linearGradient(
        colors = colors,
        start = Offset.Zero,
        end = endOffset
    )
}

fun Text(text: String, color: Color, background: Any) {

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(databaseHelper: DatabaseHelper, navController: NavController) {

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Initialize input states
    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val userID = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val chosenQuestion = remember { mutableStateOf("") }
    val answer = remember { mutableStateOf("") }

    // Initialize error states
    val firstNameError = remember { mutableStateOf(false) }
    val lastNameError = remember { mutableStateOf(false) }
    val userIDError = remember { mutableStateOf(false) }
    val emailError = remember { mutableStateOf(false) }
    val phoneError = remember { mutableStateOf(false) }
    val passwordError = remember { mutableStateOf(false) }
    val questionError = remember { mutableStateOf("") }
    val answerError = remember { mutableStateOf(false) }

    // Error messages for duplicates
    val userIDDuplicateError = remember { mutableStateOf("") }
    val emailDuplicateError = remember { mutableStateOf("") }
    val phoneDuplicateError = remember { mutableStateOf("") }

    // List of security questions
    val securityQuestions = listOf(
        "What was your first car?",
        "What is the name of the city where you were born?",
        "What is your mother's maiden name?"
    )

    val expanded = remember { mutableStateOf(false) } // To handle drop-down menu
    val generalError = remember { mutableStateOf("") } // General error message

    val colorList = listOf(Color(0xFF470404), Color(0x6F1F1F)) // Gradient colors

    // Start of the registration screen layout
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
        Box( // this box is to show the wave design, with a padding
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f)
                .padding(20.dp)

        ) {
            TopDesign()
        }
        Column( // Create a column to display the registration form
            verticalArrangement = Arrangement.Center, // Center vertically
            horizontalAlignment = Alignment.CenterHorizontally, // Center horizontally
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp)) // Rounded edges for cleaner look
                .padding(40.dp) // Padding for better design
        ) {
            Text( // Header for registration
                text = "Register",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(10.dp)) // Space between elements

            Row( // Row for First and Last Name
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp) // Spacing between input boxes
            ) {
                // Text input field for First Name
                CreateOutText(
                    value = firstName,
                    keyboardTyping = KeyboardType.Text,
                    text = "First Name",
                    modifier = Modifier
                        .weight(1f) // Evenly distribute space
                        .height(60.dp),
                    iserror = firstNameError.value // Highlight if error
                )

                // Text input field for Last Name
                CreateOutText(
                    value = lastName,
                    keyboardTyping = KeyboardType.Text,
                    text = "Last Name",
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    iserror = lastNameError.value // Highlight if error
                )
            }

            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // UserID Input Field
            CreateOutText(
                value = userID,
                keyboardTyping = KeyboardType.Text,
                text = "UserID",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                iserror = userIDError.value || userIDDuplicateError.value.isNotEmpty() // Highlight if error or duplicate
            )

            // Display UserID Duplicate Error Message
            if (userIDDuplicateError.value.isNotEmpty()) {
                Text(
                    text = userIDDuplicateError.value,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // UserID Requirements
            Text(
                text = "(minimum 8 characters, no special characters)",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // Email Address Input Field
            CreateOutText(
                value = email,
                keyboardTyping = KeyboardType.Email,
                text = "Email Address",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                iserror = emailError.value || emailDuplicateError.value.isNotEmpty() // Highlight if error or duplicate
            )

            // Display Email Duplicate Error Message
            if (emailDuplicateError.value.isNotEmpty()) {
                Text(
                    text = emailDuplicateError.value,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // Phone Number Input Field
            CreateOutText(
                value = phone,
                keyboardTyping = KeyboardType.Phone,
                text = "Phone Number",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                iserror = phoneError.value || phoneDuplicateError.value.isNotEmpty() // Highlight if error or duplicate
            )

            // Display Phone Number Duplicate Error Message
            if (phoneDuplicateError.value.isNotEmpty()) {
                Text(
                    text = phoneDuplicateError.value,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // Password Input Field
            CreateOutText(
                value = password,
                keyboardTyping = KeyboardType.Password,
                text = "Create a Password",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                iserror = passwordError.value // Highlight if error
            )

            // Password Requirements
            Text(
                text = "(Password must contain at least one number, one uppercase letter and one special character)",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // Security Question Dropdown
            Box {
                OutlinedTextField(
                    value = chosenQuestion.value, // Selected question
                    onValueChange = {}, // No input since it's read-only
                    readOnly = true, // Makes it read-only
                    label = { Text("Choose a Security Question") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded.value = true },
                    trailingIcon = { // Icon for the drop-down functionality
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Drop-Down icon",
                            modifier = Modifier.clickable { expanded.value = true }
                        )
                    },
                    isError = questionError.value.isNotEmpty(),// Highlight if error
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        containerColor = Color(0xFFE7D5D5),
                        focusedBorderColor = Color.Blue,
                        unfocusedBorderColor = Color.Gray
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)

                )
                DropdownMenu(
                    expanded = expanded.value, // If expanded
                    onDismissRequest = {
                        expanded.value = false
                    } // Closes the dropdown if you click outside
                ) {
                    securityQuestions.forEach { question -> // Iterate over the list of questions
                        DropdownMenuItem(
                            text = { Text(question) }, // Display each question as an item in the dropdown menu
                            onClick = {
                                chosenQuestion.value =
                                    question // Choose the specific question on click
                                expanded.value = false // Close the dropdown menu
                                questionError.value = "" // Clear error if any
                            }
                        )
                    }
                }
                if (questionError.value.isNotEmpty()) { // If there is an error
                    Text(
                        text = questionError.value, // Display the error
                        color = Color.Red,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp)) // Space between elements

            // Security Answer Input Field
            CreateOutText(
                value = answer,
                keyboardTyping = KeyboardType.Text,
                text = "Answer of Security Question",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                iserror = answerError.value // Highlight if error
            )

            Spacer(modifier = Modifier.height(25.dp)) // Space before the register button

            // Register Button
            Button(
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF693636),
                    contentColor = Color.White
                ),
                onClick = {
                    // Reset duplicate error messages
                    userIDDuplicateError.value = ""
                    emailDuplicateError.value = ""
                    phoneDuplicateError.value = ""

                    // Validate all fields
                    val isValid = validateAll(
                        firstName.value, firstNameError,
                        lastName.value, lastNameError,
                        userID.value, userIDError,
                        email.value, emailError,
                        phone.value, phoneError,
                        password.value, passwordError,
                        chosenQuestion.value, questionError,
                        answer.value, answerError
                    )

                    if (isValid) {
                        coroutineScope.launch(Dispatchers.IO) {
                            // Perform duplicate checks
                            val duplicateMessage = mutableListOf<String>()

                            val existingUserID = databaseHelper.getUserByUserId(userID.value)
                            if (existingUserID != null) {
                                duplicateMessage.add("UserID already exists.")
                            }

                            val existingEmail = databaseHelper.getUserByEmail(email.value)
                            if (existingEmail != null) {
                                duplicateMessage.add("Email already exists.")
                            }

                            val existingPhone = databaseHelper.getUserByPhone(phone.value)
                            if (existingPhone != null) {
                                duplicateMessage.add("Phone number already exists.")
                            }

                            withContext(Dispatchers.Main) {
                                if (duplicateMessage.isNotEmpty()) {
                                    // Update specific duplicate error messages
                                    duplicateMessage.forEach { message ->
                                        when {
                                            message.contains("UserID") -> userIDDuplicateError.value =
                                                message

                                            message.contains("Email") -> emailDuplicateError.value =
                                                message

                                            message.contains("Phone") -> phoneDuplicateError.value =
                                                message
                                        }
                                    }
                                } else {
                                    // No duplicates found, proceed to insert user
                                    val user = User(
                                        firstName = firstName.value,
                                        lastName = lastName.value,
                                        userId = userID.value,
                                        email = email.value,
                                        phone = phone.value,
                                        password = password.value,
                                        securityQuestion = chosenQuestion.value,
                                        securityAnswer = answer.value
                                    )
                                    val result = databaseHelper.insertUser(user)
                                    if (result != -1L) {
                                        Toast.makeText(
                                            context,
                                            "Registration Successful",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        navController.navigate("home/${user.userId}") {
                                            popUpTo("registration") { inclusive = true }
                                        }
                                    } else {
                                        generalError.value =
                                            "Registration failed. Please try again."
                                    }
                                }
                            }
                        }
                    } else {
                        generalError.value = "Correct the highlighted errors in the form."
                    }
                }
            ) {
                Text("Register")
            }

            Spacer(modifier = Modifier.height(10.dp)) // Space before the login option

            // Option to navigate to Login Screen
            Text(
                text = "Already Registered? Click here to login.",
                color = Color.Red,
                modifier = Modifier
                    .clickable {
                        navController.navigate("login") // Navigate to the login page
                    }
            )

            // Display General Error Message if any
            if (generalError.value.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = generalError.value,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}


//creating a function to easily make the outlinedText to save repetition/ writing code including error
@Composable
fun CreateOutText(
    value: MutableState<String>, // the current input text
    keyboardTyping: KeyboardType, // keyboard type
    text: String, // label for the3 text field
    modifier: Modifier = Modifier, // Modiefier for layout and style
    iserror: Boolean, // error indication
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value.value, // current value of the text field
        modifier = modifier.fillMaxWidth(), // make the field max
        onValueChange = { value.value = it }, // updating the field when the inputted
        label = { Text(text, fontSize = 16.sp) }, // displaying the label
        keyboardOptions = KeyboardOptions(keyboardType = keyboardTyping), // assigning the keyboard type
        singleLine = true, // input must be in one line
        isError = iserror,// highlight the field in the case of an error
        visualTransformation = visualTransformation,
        colors = TextFieldDefaults.outlinedTextFieldColors(
            containerColor = Color(0xFFE7D5D5),
            focusedBorderColor = Color.Blue,
            unfocusedBorderColor = Color.Gray
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
    )

}


// VALIDATION FUNCTIONS INSIDE VALIDATOR CLASS
class Validator {
    companion object {
        //function to validate the first name, ensures not blank and all letters
        fun validateFirstName(firstName: String): Boolean {
            return firstName.isNotBlank() && firstName.all { it.isLetter() }
        }

        //the same thign with the last name
        fun validateLastName(lastName: String): Boolean {
            return lastName.isNotBlank() && lastName.all { it.isLetter() }
        }

        //UserID validation, length of at least 8 and only letters or digits
        fun validateUserID(userID: String): Boolean {
            return userID.length >= 8 && userID.all {
                it.isLetterOrDigit()
            }
        }

        //email address validation, ensures it follows the email format
        fun validateEmailAddress(email: String): Boolean { // checking if email matches the format
            return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        }

        //phone number validation, ensures its 10 digits
        fun validatePhoneNumber(phone: String): Boolean {
            return phone.length == 10 && phone.all { it.isDigit() }
        }

        // password validation, ensures it meets all passport requirements as shown below
        fun validatePassword(password: String): Boolean { // password validation
            return password.length >= 8 &&
                    password.any { it.isDigit() } && // have one digit
                    password.any { it.isLowerCase() } && // have one lowercase
                    password.any { it.isUpperCase() } &&// have one uppercase
                    password.any { !it.isLetterOrDigit() } // have a special character
        }
    }

}


//Function that validated all input fields and errors
fun validateAll(
    firstName: String, firstNameError: MutableState<Boolean>, // mutable since it will change
    lastName: String, lastNameError: MutableState<Boolean>,
    userID: String, userIDError: MutableState<Boolean>,
    email: String, emailError: MutableState<Boolean>,
    phone: String, phoneError: MutableState<Boolean>,
    password: String, passwordError: MutableState<Boolean>,
    question: String, questionError: MutableState<String>,
    answer: String, answerError: MutableState<Boolean>
): Boolean {

    //validate first name
    firstNameError.value = !Validator.validateFirstName(firstName)
    //validating last name
    lastNameError.value = !Validator.validateLastName(lastName)
    // validating userID
    userIDError.value = !Validator.validateUserID(userID)
    //validate email
    emailError.value = !Validator.validateEmailAddress(email)
    // validate phone
    phoneError.value = !Validator.validatePhoneNumber(phone)
    //validate password
    passwordError.value = !Validator.validatePassword(password)
    // vaidate question
    questionError.value = if (question.isNotBlank()) {
        ""
    } else {
        "Select a security question."
    }
    //validate answer
    answerError.value = answer.isBlank()

    // return if all the fields are valid or not
    return !firstNameError.value &&
            !lastNameError.value &&
            !userIDError.value &&
            !emailError.value &&
            !phoneError.value &&
            !passwordError.value &&
            questionError.value.isEmpty() &&
            !answerError.value
}

//FUNCTION THAT CHECKS FOR DUPLICATES WHILE REGISTERING
suspend fun checkDuplicate(
    databaseHelper: DatabaseHelper,
    userID: String,
    email: String,
    phone: String
): List<String> {
    val existsErrors = mutableListOf<String>()

    val existingUserID = databaseHelper.getUserByUserId(userID)
    if (existingUserID != null) { // Check if UserID already exists
        existsErrors.add("UserID already exists.")
    }

    val existingEmail = databaseHelper.getUserByEmail(email)
    if (existingEmail != null) { // Check if Email already exists
        existsErrors.add("Email already exists.")
    }

    val existingPhone = databaseHelper.getUserByPhone(phone)
    if (existingPhone != null) { // Check if Phone number already exists
        existsErrors.add("Phone number already exists.")
    }

    return existsErrors
}


//This is just to show preview, remove later if neccessary
@Preview(showBackground = true)
@Composable
fun PreviewRegistrationScreen() {
    MaterialTheme {
        val mockDatabaseHelper = DatabaseHelper(LocalContext.current) // Pass a dummy instance
        RegistrationScreen(
            databaseHelper = mockDatabaseHelper,
            navController = rememberNavController()
        )
    }
}