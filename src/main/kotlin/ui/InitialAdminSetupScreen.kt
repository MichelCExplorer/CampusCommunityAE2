package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun InitialAdminSetupScreen(onCreateAdmin: (String, String) -> Boolean) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("INITIAL ADMINISTRATOR SETUP")
        Text("Create the first administrator account for this database.")
        OutlinedTextField(username, { username = it }, label = { Text("Administrator username") })
        OutlinedTextField(
            password, { password = it }, label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(if (passwordVisible) "HIDE" else "SHOW")
                }
            }
        )
        OutlinedTextField(
            confirmPassword, { confirmPassword = it }, label = { Text("Confirm password") },
            visualTransformation = if (confirmationVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { confirmationVisible = !confirmationVisible }) {
                    Text(if (confirmationVisible) "HIDE" else "SHOW")
                }
            }
        )
        if (error.isNotBlank()) Text(error, color = Color.Red)
        Button(onClick = {
            error = when {
                username.isBlank() -> "Enter an administrator username."
                password.length < 8 -> "Use a password with at least 8 characters."
                password != confirmPassword -> "The passwords do not match."
                !onCreateAdmin(username.trim(), password) ->
                    "An administrator already exists or the account could not be saved. Return to login."
                else -> "Administrator created. Return to login to sign in."
            }
        }) { Text("CREATE ADMINISTRATOR") }
    }
}
