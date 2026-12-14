package com.example.ui.screens.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.ClientEntity
import com.example.data.model.ServiceEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.openWhatsAppMessage
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertSoft
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDark
import com.example.ui.theme.DustyRoseSoft
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenSoft
import com.example.ui.theme.SurfaceTinted
import com.example.ui.theme.WarmMutedText

@Composable
fun ServicesScreen(
    services: List<ServiceEntity>,
    onBack: () -> Unit,
    onSaveService: (ServiceEntity) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit
) {
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = OffWhiteBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = DustyRose,
                contentColor = CardSurface,
                modifier = Modifier.testTag("add_service_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Novo serviço")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MakeAgendaTopBar(
                title = "Serviços e Pacotes",
                subtitle = "Valores, duração e combos de noivas",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(services, key = { it.id }) { service ->
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EditorialPillBadge(
                                        text = service.category,
                                        containerColor = if (service.isPackage) ChampagneGoldSoft else DustyRoseSoft,
                                        contentColor = if (service.isPackage) ChampagneGoldDark else DustyRoseDark,
                                        icon = if (service.isPackage) Icons.Rounded.Groups else null
                                    )
                                    if (!service.isActive) {
                                        EditorialPillBadge(
                                            text = "Oculto",
                                            containerColor = SurfaceTinted,
                                            contentColor = WarmMutedText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = service.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EditorialBlack
                                )
                                Text(
                                    text = service.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                            Switch(
                                checked = service.isActive,
                                onCheckedChange = { onSaveService(service.copy(isActive = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = CardSurface, checkedTrackColor = DustyRose)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = SchedulingEngine.formatCurrency(service.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DustyRoseDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (service.isPackage) {
                                        "${SchedulingEngine.formatDuration(service.durationMinutes)} • inclui ${service.includedPeopleCount} pessoa(s)"
                                    } else {
                                        "Duração: ${SchedulingEngine.formatDuration(service.durationMinutes)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                            Row {
                                IconButton(onClick = { editingService = service }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar serviço", tint = EditorialBlack)
                                }
                                IconButton(onClick = { onDeleteService(service) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Excluir serviço", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingService != null) {
        ServiceEditorDialog(
            initial = editingService,
            onDismiss = {
                showCreateDialog = false
                editingService = null
            },
            onSave = { saved ->
                onSaveService(saved)
                showCreateDialog = false
                editingService = null
            }
        )
    }
}

@Composable
private fun ServiceEditorDialog(
    initial: ServiceEntity?,
    onDismiss: () -> Unit,
    onSave: (ServiceEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Social") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var priceText by remember { mutableStateOf(initial?.price?.toInt()?.toString() ?: "220") }
    var durationText by remember { mutableStateOf(initial?.durationMinutes?.toString() ?: "60") }
    var isPackage by remember { mutableStateOf(initial?.isPackage ?: false) }
    var includedPeopleText by remember { mutableStateOf((initial?.includedPeopleCount ?: 1).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Text(
                text = if (initial == null) "Novo serviço ou pacote" else "Editar serviço",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do serviço") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoria (Social, Noiva, Pacote Grupo)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Preço (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Duração (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição curta") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("É pacote (Noiva / Grupo)?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPackage, onCheckedChange = { isPackage = it })
                }
                if (isPackage) {
                    OutlinedTextField(
                        value = includedPeopleText,
                        onValueChange = { includedPeopleText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Pessoas incluídas no pacote") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val price = priceText.toDoubleOrNull() ?: 200.0
                    val duration = durationText.toIntOrNull()?.coerceAtLeast(30) ?: 60
                    val people = if (isPackage) includedPeopleText.toIntOrNull()?.coerceAtLeast(1) ?: 2 else 1
                    if (name.isNotBlank()) {
                        onSave(
                            ServiceEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                category = category.trim().ifBlank { "Social" },
                                description = description.trim().ifBlank { "Produção profissional personalizada." },
                                price = price,
                                durationMinutes = duration,
                                isPackage = isPackage,
                                includedPeopleCount = people,
                                isActive = initial?.isActive ?: true
                            )
                        )
                    }
                }
            ) {
                Text("Salvar", color = DustyRoseDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = WarmMutedText)
            }
        }
    )
}

@Composable
fun ClientsListScreen(
    clients: List<ClientEntity>,
    appointments: List<AppointmentEntity>,
    onOpenClientDetail: (Long) -> Unit,
    onAddClient: (ClientEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showNewClientDialog by remember { mutableStateOf(false) }

    val filtered = remember(clients, query) {
        if (query.isBlank()) clients
        else clients.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.whatsapp.contains(query, ignoreCase = true) ||
                it.skinTone.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = OffWhiteBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewClientDialog = true },
                containerColor = DustyRose,
                contentColor = CardSurface,
                modifier = Modifier.testTag("add_client_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nova cliente")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MakeAgendaTopBar(
                title = "Clientes",
                subtitle = "Ficha técnica, pele, alergias e histórico"
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar por nome, WhatsApp ou tom de pele...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = WarmMutedText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { client ->
                    val visits = appointments.count { it.clientId == client.id }
                    val hasAllergy = client.allergies.isNotBlank() &&
                        !client.allergies.contains("nenhuma", ignoreCase = true)

                    LuxuryCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_card_${client.id}"),
                        onClick = { onOpenClientDetail(client.id) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(DustyRoseSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = client.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DustyRoseDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = client.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${client.skinTone} • ${client.skinType}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            EditorialPillBadge(
                                text = "$visits atend.",
                                containerColor = SurfaceTinted,
                                contentColor = EditorialBlack
                            )
                        }

                        if (hasAllergy || client.photoAuthorized) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (hasAllergy) {
                                    EditorialPillBadge(
                                        text = "Alergia registrada",
                                        containerColor = CrimsonAlertSoft,
                                        contentColor = CrimsonAlert,
                                        icon = Icons.Rounded.WarningAmber
                                    )
                                }
                                if (client.photoAuthorized) {
                                    EditorialPillBadge(
                                        text = "Foto autorizada",
                                        containerColor = SageGreenSoft,
                                        contentColor = SageGreen,
                                        icon = Icons.Rounded.PhotoCamera
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewClientDialog) {
        var name by remember { mutableStateOf("") }
        var whatsapp by remember { mutableStateOf("") }
        var skinTone by remember { mutableStateOf("Médio neutro") }
        var skinType by remember { mutableStateOf("Mista") }
        var allergies by remember { mutableStateOf("Nenhuma conhecida") }

        AlertDialog(
            onDismissRequest = { showNewClientDialog = false },
            containerColor = CardSurface,
            title = { Text("Nova cliente", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = skinTone,
                        onValueChange = { skinTone = it },
                        label = { Text("Tom de pele") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = skinType,
                        onValueChange = { skinType = it },
                        label = { Text("Tipo de pele") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it },
                        label = { Text("Alergias") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddClient(
                                ClientEntity(
                                    name = name.trim(),
                                    whatsapp = whatsapp.trim().ifBlank { "11999990000" },
                                    instagram = "",
                                    skinTone = skinTone.trim(),
                                    skinType = skinType.trim(),
                                    allergies = allergies.trim(),
                                    preferences = "",
                                    photoAuthorized = false,
                                    notes = ""
                                )
                            )
                            showNewClientDialog = false
                        }
                    }
                ) {
                    Text("Cadastrar", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewClientDialog = false }) {
                    Text("Cancelar", color = WarmMutedText)
                }
            }
        )
    }
}

@Composable
fun ClientDetailScreen(
    client: ClientEntity?,
    clientAppointments: List<AppointmentEntity>,
    onBack: () -> Unit,
    onSaveClient: (ClientEntity) -> Unit,
    onOpenAppointmentDetail: (Long) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Ficha da cliente",
            subtitle = client?.name,
            onBack = onBack
        )

        if (client == null) {
            Text("Cliente não encontrada.", modifier = Modifier.padding(16.dp))
            return
        }

        var skinTone by remember(client.id) { mutableStateOf(client.skinTone) }
        var skinType by remember(client.id) { mutableStateOf(client.skinType) }
        var allergies by remember(client.id) { mutableStateOf(client.allergies) }
        var preferences by remember(client.id) { mutableStateOf(client.preferences) }
        var notes by remember(client.id) { mutableStateOf(client.notes) }
        var photoAuthorized by remember(client.id) { mutableStateOf(client.photoAuthorized) }
        var savedFeedback by remember { mutableStateOf(false) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(client.name, style = MaterialTheme.typography.headlineMedium, color = EditorialBlack)
                    Text(
                        text = "WhatsApp: ${client.whatsapp} ${if (client.instagram.isNotBlank()) "• ${client.instagram}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WhatsAppActionButton(
                        text = "Chamar ${client.name.substringBefore(" ")} no WhatsApp",
                        onClick = {
                            openWhatsAppMessage(
                                context,
                                client.whatsapp,
                                "Olá, ${client.name}! Tudo bem?"
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Ficha técnica de maquiagem", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = skinTone,
                        onValueChange = { skinTone = it; savedFeedback = false },
                        label = { Text("Tom e subtom de pele") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = skinType,
                        onValueChange = { skinType = it; savedFeedback = false },
                        label = { Text("Tipo de pele (oleosa, mista, seca, sensível)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it; savedFeedback = false },
                        label = { Text("Alergias e sensibilidades") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = preferences,
                        onValueChange = { preferences = it; savedFeedback = false },
                        label = { Text("Preferências e produtos que funcionaram") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it; savedFeedback = false },
                        label = { Text("Observações gerais") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Autorização de uso de imagem (LGPD)",
                                style = MaterialTheme.typography.titleSmall,
                                color = EditorialBlack
                            )
                            Text(
                                text = "Permite publicar antes/depois no portfólio e Instagram.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                        Switch(
                            checked = photoAuthorized,
                            onCheckedChange = { photoAuthorized = it; savedFeedback = false },
                            colors = SwitchDefaults.colors(checkedThumbColor = CardSurface, checkedTrackColor = SageGreen)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = if (savedFeedback) "Ficha salva!" else "Salvar ficha técnica",
                        onClick = {
                            onSaveClient(
                                client.copy(
                                    skinTone = skinTone.trim(),
                                    skinType = skinType.trim(),
                                    allergies = allergies.trim(),
                                    preferences = preferences.trim(),
                                    notes = notes.trim(),
                                    photoAuthorized = photoAuthorized
                                )
                            )
                            savedFeedback = true
                        },
                        containerColor = if (savedFeedback) SageGreen else DustyRose,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_client_profile_button"
                    )
                }
            }

            item {
                Text(
                    text = "Histórico de atendimentos (${clientAppointments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = EditorialBlack
                )
            }

            if (clientAppointments.isEmpty()) {
                item {
                    Text("Ainda não há atendimentos registrados.", style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                }
            } else {
                items(clientAppointments, key = { it.id }) { appt ->
                    AppointmentCompactCard(
                        appointment = appt,
                        onClick = { onOpenAppointmentDetail(appt.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
