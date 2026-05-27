package com.stevencorne.gymhelper.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.R
import com.stevencorne.gymhelper.ui.theme.BackgroundWhite
import com.stevencorne.gymhelper.ui.theme.PrimaryRed
import com.stevencorne.gymhelper.ui.theme.TextGray
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.AuthResponse
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach




@Composable
fun SignInScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val authManager = remember {
        AuthManager(context)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite),
    ) {

        Image(
            painter = painterResource(id = R.drawable.logo_gym_helper_nobg),
            contentDescription = "Background Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .scale(1.15f)
                .align(Alignment.Center)
                .padding(top = 20.dp),
            alpha = 0.15f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            NamaLogo(
                text = "GymHelper",
                fontSize = 65.sp,
                fillColor = PrimaryRed,
                outlineColor = Color.Black,
                strokeWidth = 24f
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .background(BackgroundWhite.copy(alpha = 0.4f), shape = RoundedCornerShape(24.dp))
                    .border(2.5.dp, Color.Black, shape = RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "Email Address",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    CustomTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "Email Address",
                        leadingIcon = Icons.Outlined.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Password",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    CustomTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Password",
                        leadingIcon = Icons.Outlined.Lock,
                        trailingIcon = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        onTrailingIconClick = { passwordVisible = !passwordVisible },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty()) {

                                Toast.makeText(
                                    context,
                                    "Email dan password wajib diisi",
                                    Toast.LENGTH_SHORT
                                ).show()

                                return@Button
                            }

                            authManager.signInUserWithEmail(email, password)
                                .onEach { result ->

                                    if (result is AuthResponse.Success) {

                                        Toast.makeText(
                                            context,
                                            "Login berhasil",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        Log.d("Login", "Berhasil Login")

                                        onNavigateToHome()

                                    } else if (result is AuthResponse.Error) {

                                        Toast.makeText(
                                            context,
                                            "Email atau password salah",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        Log.e("Login Error", result.Message ?: "Unknown Error")
                                    }
                                }
                                .launchIn(coroutineScope)


                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(12.dp),
                                clip = false
                            ),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Masuk",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = buildAnnotatedString {
                                append("Belum punya akun? ")
                                withStyle(style = SpanStyle(color = PrimaryRed, fontWeight = FontWeight.Bold)) {
                                    append("Daftar")
                                }
                            },
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.clickable {
                                onNavigateToSignUp()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        decorationBox = { innerTextField ->
            Column(modifier = modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = TextGray,

                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Area Teks
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = TextGray,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }

                    if (trailingIcon != null) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = "Toggle Visibility",
                            tint = TextGray,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onTrailingIconClick?.invoke() }
                        )
                    }
                }
                HorizontalDivider(thickness = 1.5.dp, color = Color.Black)
            }
        }
    )
}


@Preview(showBackground = true, device = "spec:width=1080px,height=2280px,dpi=400", backgroundColor = 0xFFFFFFFF)
@Composable
fun SignInScreenPreview() {
    MaterialTheme {
        SignInScreen(onNavigateToHome = {}, onNavigateToSignUp = {})
    }
}