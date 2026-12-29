package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppBrandMark
import com.example.ui.components.DiaryCard
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyTintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelTintSoft

@Composable
fun AuthScreen(
    isSupabaseConfigured: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onClearMessages: () -> Unit
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Daftar
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundIce)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Minimalist Healthcare Brand Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppBrandMark(size = 64.dp)
                Text(
                    text = "My Period Diary",
                    style = MaterialTheme.typography.displaySmall,
                    color = MidnightNavy,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pencatat siklus menstruasi pribadi yang modern, aman, dan terorganisir per tahun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SteelBlue,
                    textAlign = TextAlign.Center
                )
            }

            if (!isSupabaseConfigured) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SteelTintSoft,
                    border = BorderStroke(1.dp, SteelBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = SapphireBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Konfigurasi Supabase Diperlukan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MidnightNavy
                            )
                            Text(
                                text = "Isi SUPABASE_URL dan SUPABASE_ANON_KEY di panel Secrets AI Studio, lalu jalankan skrip supabase_schema.sql di SQL Editor Supabase Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                        }
                    }
                }
            }

            DiaryCard(cornerRadius = 20.dp, elevation = 3.dp) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BackgroundIce)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AuthSegmentTab(
                            label = "Masuk",
                            selected = selectedMode == 0,
                            onClick = {
                                selectedMode = 0
                                onClearMessages()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_login")
                        )
                        AuthSegmentTab(
                            label = "Daftar",
                            selected = selectedMode == 1,
                            onClick = {
                                selectedMode = 1
                                onClearMessages()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_register")
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavyTintSoft,
                            border = BorderStroke(1.dp, MidnightNavy.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MidnightNavy,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (infoMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SapphireTintSoft,
                            border = BorderStroke(1.dp, SapphireBlue.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = SapphireBlue,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Outlined.Email, contentDescription = null, tint = SapphireBlue)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = SilverBorder,
                            focusedLabelColor = SapphireBlue,
                            unfocusedLabelColor = SteelBlue,
                            focusedTextColor = MidnightNavy,
                            unfocusedTextColor = MidnightNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Kata Sandi") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = SapphireBlue)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Tampilkan sandi",
                                    tint = SteelBlue
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = SilverBorder,
                            focusedLabelColor = SapphireBlue,
                            unfocusedLabelColor = SteelBlue,
                            focusedTextColor = MidnightNavy,
                            unfocusedTextColor = MidnightNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (selectedMode == 1) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Konfirmasi Kata Sandi") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = SapphireBlue)
                            },
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SapphireBlue,
                                unfocusedBorderColor = SilverBorder,
                                focusedLabelColor = SapphireBlue,
                                unfocusedLabelColor = SteelBlue,
                                focusedTextColor = MidnightNavy,
                                unfocusedTextColor = MidnightNavy
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_confirm_password_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            if (selectedMode == 0) {
                                onSignIn(email, password)
                            } else {
                                onSignUp(email, password, confirmPassword)
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (selectedMode == 0) "Masuk" else "Buat Akun Pribadi",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SilverBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = SapphireBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Privasi terjamin. Setiap akun hanya dapat mengakses data miliknya sendiri melalui autentikasi Supabase RLS.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthSegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PureWhite else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) SapphireBlue else SteelBlue
            )
        }
    }
}
