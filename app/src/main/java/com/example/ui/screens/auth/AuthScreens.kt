package com.example.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.ArtistProfileEntity
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DustyRoseDark
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.WarmMutedText

@Composable
fun ArtistSignupScreen(
    existingProfile: ArtistProfileEntity?,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit,
    onCompleteSignup: (
        name: String,
        studioName: String,
        email: String,
        city: String,
        instagram: String,
        whatsapp: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(existingProfile?.name ?: "") }
    var studioName by remember { mutableStateOf(existingProfile?.studioName ?: "") }
    var email by remember { mutableStateOf(existingProfile?.email ?: "") }
    var city by remember { mutableStateOf(existingProfile?.city ?: "São Paulo - SP") }
    var instagram by remember { mutableStateOf(existingProfile?.instagramHandle ?: "@") }
    var whatsapp by remember { mutableStateOf(existingProfile?.whatsappNumber ?: "") }
    var password by remember { mutableStateOf("12345678") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Criar conta",
            subtitle = "Comece seu teste grátis de 14 dias",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EditorialPillBadge(
                    text = "Configuração em menos de 3 minutos",
                    containerColor = ChampagneGoldSoft,
                    contentColor = ChampagneGoldDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Seu link da bio profissional começa aqui",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Seu nome profissional") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("signup_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = studioName,
                        onValueChange = { studioName = it },
                        label = { Text("Nome do Studio (ou seu nome)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Cidade e Estado") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = instagram,
                        onValueChange = { instagram = it },
                        label = { Text("Instagram (ex: @seuperfil)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp profissional com DDD") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail de acesso") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Crie uma senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = "Criar conta e abrir meu painel",
                        onClick = {
                            onCompleteSignup(name, studioName, email, city, instagram, whatsapp)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "signup_submit_button"
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(onClick = onGoToLogin) {
                        Text("Já tenho conta • Fazer login", color = DustyRoseDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ArtistLoginScreen(
    defaultEmail: String,
    onBack: () -> Unit,
    onGoToSignup: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var email by remember { mutableStateOf(defaultEmail.ifBlank { "camila@makeagendapro.app" }) }
    var password by remember { mutableStateOf("12345678") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Entrar",
            subtitle = "Acesse sua agenda MakeAgenda Pro",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Bem-vinda de volta",
                    style = MaterialTheme.typography.displayMedium,
                    color = EditorialBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Entre para acompanhar suas solicitações, sinais via Pix e agenda do dia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMutedText
                )
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryActionButton(
                        text = "Entrar no Painel",
                        onClick = { onLoginSuccess(email) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "login_submit_button"
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(onClick = onGoToSignup) {
                        Text("Ainda não tem conta? Testar 14 dias grátis", color = DustyRoseDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
