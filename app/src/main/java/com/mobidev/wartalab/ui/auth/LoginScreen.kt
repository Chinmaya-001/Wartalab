package com.mobidev.wartalab.ui.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mobidev.wartalab.R
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.ui.theme.playfairDisplay
import com.mobidev.wartalab.ui.theme.urbanist

// Colors
private val ScreenBackground = Color(0xFFF5F4EF)
private val CardBackground = Color(0xFFFFFFFF)
private val DarkOlive = Color(0xFF3D4C2F)
private val LabelColor = Color(0xFF2C2C2C)
private val PlaceholderColor = Color(0xFFAAAAAA)
private val FieldBorder = Color(0xFFE0DDD5)
private val FieldBackground = Color(0xFFF9F8F5)
private val SubtitleColor = Color(0xFF6B6B6B)
private val FooterColor = Color(0xFF8A8A7A)
private val LinkColor = Color(0xFF3D4C2F)

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Top Logo ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, top = 48.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
           Image(
               painter = painterResource(R.drawable.wartalab_logo_no_bg),
               contentDescription = "Wartalab Logo",
               modifier = Modifier.size(55.dp).offset(x=13.dp)
           )
            Text(
                text = " artalab",
                fontSize = 22.sp,
                fontFamily = urbanist,
                fontWeight = FontWeight.Bold,
                color = DarkOlive
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Card ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CardBackground)
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sign In heading
            Text(
                text = "Login",
                fontSize = 32.sp,
                fontFamily = urbanist,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Please enter your credentials to\nproceed.",
                fontSize = 14.sp,
                fontFamily = urbanist,
                fontWeight = FontWeight.Normal,
                color = SubtitleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── EMAIL ADDRESS label ──
            Text(
                text = "EMAIL ADDRESS",
                fontSize = 12.sp,
                fontFamily = urbanist,
                fontWeight = FontWeight.Bold,
                color = LabelColor,
                letterSpacing = 1.5.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            // Email field
            StyledTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "editor@wartalab.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isPassword = false
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── PASSWORD label + FORGOT? ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASSWORD",
                    fontSize = 12.sp,
                    fontFamily = urbanist,
                    fontWeight = FontWeight.Bold,
                    color = LabelColor,
                    letterSpacing = 1.5.sp
                )

            }

            Spacer(modifier = Modifier.height(8.dp))

            // Password field
            StyledTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "••••••••",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isPassword = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Login Button ──
            Button(
                onClick = {
                    isLoading = true
                    error = null

                    authViewModel.login("User", email, password) { success ->
                        isLoading = false
                        if (success) {
                            onLoginSuccess()
                        } else {
                            error = "Login failed"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkOlive,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLoading) "Loading..." else "Login",
                    fontSize = 15.sp,
                    fontFamily = urbanist,
                    fontWeight = FontWeight.Bold
                )
            }

            // Show error toast
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

    }
}


@Composable
private fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isPassword: Boolean = false
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 15.sp,
            fontFamily = urbanist
        ),
        keyboardOptions = keyboardOptions,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FieldBackground)
                    .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = PlaceholderColor,
                        fontSize = 15.sp,
                        fontFamily = urbanist
                    )
                }
                innerTextField()
            }
        }
    )
}