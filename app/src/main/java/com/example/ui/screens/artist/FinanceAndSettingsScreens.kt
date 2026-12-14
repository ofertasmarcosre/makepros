package com.example.ui.screens.artist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.DepositType
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.MetricCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDark
import com.example.ui.theme.DustyRoseSoft
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

@Composable
fun FinanceScreen(
    appointments: List<AppointmentEntity>,
    onOpenAppointmentDetail: (Long) -> Unit,
    onOpenPixSettings: () -> Unit
) {
    var filter by remember { mutableStateOf("TODOS") }

    val totalReceived = appointments.sumOf { appt ->
        when {
            appt.remainingPaid -> appt.totalAmount
            appt.depositPaid -> appt.depositAmount
            else -> 0.0
        }
    }
    val depositsReceived = appointments.filter { it.depositPaid }.sumOf { it.depositAmount }
    val pendingReceivables = appointments
        .filter {
            it.status == AppointmentStatus.CONFIRMADA.dbValue ||
                it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
        }
        .sumOf { if (it.depositPaid) it.remainingAmount else it.totalAmount }

    val filtered = remember(appointments, filter) {
        when (filter) {
            "RECEBIDOS" -> appointments.filter { it.depositPaid || it.remainingPaid }
            "PENDENTES" -> appointments.filter {
                !it.remainingPaid &&
                    it.status != AppointmentStatus.CANCELADA.dbValue &&
                    it.status != AppointmentStatus.FALTA.dbValue
            }
            else -> appointments
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Financeiro simples",
            subtitle = "Sinais recebidos, saldos e previsão",
            trailing = {
                IconButton(onClick = onOpenPixSettings) {
                    Icon(Icons.Rounded.Pix, contentDescription = "Configurar sinal Pix", tint = SageGreen)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Total recebido",
                        value = SchedulingEngine.formatCurrency(totalReceived),
                        caption = "Em caixa",
                        accentColor = SageGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "A receber",
                        value = SchedulingEngine.formatCurrency(pendingReceivables),
                        caption = "Agenda confirmada",
                        accentColor = ChampagneGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ChampagneGoldSoft,
                    borderColor = ChampagneGold.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Proteção contra faltas (Sinais Pix)", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldDark)
                            Text(
                                text = "${SchedulingEngine.formatCurrency(depositsReceived)} recebidos antecipadamente via sinal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EditorialBlack
                            )
                        }
                        TextButton(onClick = onOpenPixSettings) {
                            Text("Configurar", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TODOS" to "Todos", "RECEBIDOS" to "Recebidos", "PENDENTES" to "A receber").forEach { (k, label) ->
                        FilterChip(
                            selected = filter == k,
                            onClick = { filter = k },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DustyRose,
                                selectedLabelColor = CardSurface,
                                containerColor = CardSurface
                            )
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { appt ->
                val paidNow = when {
                    appt.remainingPaid -> appt.totalAmount
                    appt.depositPaid -> appt.depositAmount
                    else -> 0.0
                }
                val stillDue = when {
                    appt.statusEnum == AppointmentStatus.CANCELADA || appt.statusEnum == AppointmentStatus.FALTA -> 0.0
                    appt.remainingPaid -> 0.0
                    appt.depositPaid -> appt.remainingAmount
                    else -> appt.totalAmount
                }

                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenAppointmentDetail(appt.id) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(appt.clientName, style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                            Text(
                                text = "${appt.serviceName} • ${SchedulingEngine.formatDateShort(appt.dateIso)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                        StatusBadge(status = appt.statusEnum)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pago: ${SchedulingEngine.formatCurrency(paidNow)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SageGreen
                        )
                        Text(
                            text = if (stillDue > 0) "Pendente: ${SchedulingEngine.formatCurrency(stillDue)}" else "Quitado (${appt.paymentMethod})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (stillDue > 0) AmberWarning else WarmMutedText
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun ScheduleSettingsScreen(
    profile: ArtistProfileEntity?,
    blockedSlots: List<BlockedSlotEntity>,
    neighborhoodFees: List<NeighborhoodFeeEntity>,
    onBack: () -> Unit,
    onSaveProfile: (ArtistProfileEntity) -> Unit,
    onAddBlock: (BlockedSlotEntity) -> Unit,
    onRemoveBlock: (BlockedSlotEntity) -> Unit,
    onAddNeighborhoodFee: (NeighborhoodFeeEntity) -> Unit,
    onDeleteNeighborhoodFee: (NeighborhoodFeeEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Horários e Deslocamento",
            subtitle = "Dias ativos, intervalos, bloqueios e bairros",
            onBack = onBack
        )

        if (profile == null) return

        var selectedDays by remember(profile.id) {
            mutableStateOf(profile.workingDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet())
        }
        var startHour by remember(profile.id) { mutableStateOf(profile.workStartMinutes / 60) }
        var endHour by remember(profile.id) { mutableStateOf(profile.workEndMinutes / 60) }
        var travelBuffer by remember(profile.id) { mutableStateOf(profile.travelBufferMinutes) }
        var requireApproval by remember(profile.id) { mutableStateOf(profile.requireApproval) }
        var savedMsg by remember { mutableStateOf(false) }
        var showBlockDialog by remember { mutableStateOf(false) }
        var showFeeDialog by remember { mutableStateOf(false) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Dias de atendimento", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(10.dp))
                    val days = listOf(1 to "Dom", 2 to "Seg", 3 to "Ter", 4 to "Qua", 5 to "Qui", 6 to "Sex", 7 to "Sáb")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        days.forEach { (num, label) ->
                            val active = selectedDays.contains(num)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedDays = if (active) selectedDays - num else selectedDays + num
                                        savedMsg = false
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) DustyRose else OffWhiteBg,
                                border = BorderStroke(1.dp, if (active) DustyRose else SubtleBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) CardSurface else EditorialBlack
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Expediente padrão", style = MaterialTheme.typography.titleSmall, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7, 8, 9, 10).forEach { h ->
                            FilterChip(
                                selected = startHour == h,
                                onClick = { startHour = h; savedMsg = false },
                                label = { Text("Início ${h}h") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(18, 19, 20, 21).forEach { h ->
                            FilterChip(
                                selected = endHour == h,
                                onClick = { endHour = h; savedMsg = false },
                                label = { Text("Fim ${h}h") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Intervalo / deslocamento entre atendimentos", style = MaterialTheme.typography.titleSmall, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = travelBuffer == mins,
                                onClick = { travelBuffer = mins; savedMsg = false },
                                label = { Text("${mins}m") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Exigir aprovação antes de confirmar", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Você revisa cada solicitação antes de liberar o horário.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                        Switch(
                            checked = requireApproval,
                            onCheckedChange = { requireApproval = it; savedMsg = false },
                            colors = SwitchDefaults.colors(checkedThumbColor = CardSurface, checkedTrackColor = DustyRose)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryActionButton(
                        text = if (savedMsg) "Configurações salvas!" else "Salvar regras de agenda",
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    workingDaysCsv = selectedDays.sorted().joinToString(","),
                                    workStartMinutes = startHour * 60,
                                    workEndMinutes = endHour * 60,
                                    travelBufferMinutes = travelBuffer,
                                    requireApproval = requireApproval
                                )
                            )
                            savedMsg = true
                        },
                        containerColor = if (savedMsg) SageGreen else DustyRose,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_schedule_settings_button"
                    )
                }
            }

            // Blocked Slots Section
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dias e horários bloqueados", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showBlockDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bloquear", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (blockedSlots.isEmpty()) {
                        Text("Nenhum bloqueio ativo.", style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                    } else {
                        blockedSlots.forEach { block ->
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${SchedulingEngine.formatDateWithWeekday(block.dateIso)} • ${if (block.fullDay) "Dia inteiro" else "${SchedulingEngine.formatMinutes(block.startMinutes)}-${SchedulingEngine.formatMinutes(block.endMinutes)}"}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EditorialBlack
                                    )
                                    Text(block.reason, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                                }
                                IconButton(onClick = { onRemoveBlock(block) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remover bloqueio", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }

            // Home Service Neighborhood Fees
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Taxas de deslocamento (Domicílio)", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showFeeDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Região", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                        }
                    }
                    neighborhoodFees.forEach { fee ->
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fee.name, style = MaterialTheme.typography.labelLarge, color = EditorialBlack)
                                Text(
                                    text = "${fee.distanceRange} • +${fee.extraTravelMinutes} min deslocamento",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                            Text(
                                text = SchedulingEngine.formatCurrency(fee.fee),
                                style = MaterialTheme.typography.labelLarge,
                                color = DustyRoseDark
                            )
                            IconButton(onClick = { onDeleteNeighborhoodFee(fee) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remover região", tint = CrimsonAlert)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        if (showBlockDialog) {
            var dayOffset by remember { mutableStateOf(1) }
            var fullDay by remember { mutableStateOf(true) }
            var reason by remember { mutableStateOf("Compromisso pessoal / folga") }

            AlertDialog(
                onDismissRequest = { showBlockDialog = false },
                containerColor = CardSurface,
                title = { Text("Bloquear agenda", style = MaterialTheme.typography.headlineSmall) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Escolha o dia:", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0 to "Hoje", 1 to "Amanhã", 2 to "+2 dias", 3 to "+3 dias").forEach { (off, label) ->
                                FilterChip(
                                    selected = dayOffset == off,
                                    onClick = { dayOffset = off },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bloquear o dia inteiro?")
                            Switch(checked = fullDay, onCheckedChange = { fullDay = it })
                        }
                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            label = { Text("Motivo do bloqueio") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onAddBlock(
                                BlockedSlotEntity(
                                    dateIso = SchedulingEngine.todayIso(dayOffset),
                                    startMinutes = if (fullDay) 8 * 60 else 13 * 60,
                                    endMinutes = if (fullDay) 20 * 60 else 17 * 60,
                                    fullDay = fullDay,
                                    reason = reason.ifBlank { "Horário bloqueado" }
                                )
                            )
                            showBlockDialog = false
                        }
                    ) {
                        Text("Confirmar bloqueio", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBlockDialog = false }) { Text("Cancelar") }
                }
            )
        }

        if (showFeeDialog) {
            var regionName by remember { mutableStateOf("") }
            var distance by remember { mutableStateOf("Até 10 km") }
            var feeAmount by remember { mutableStateOf("60") }

            AlertDialog(
                onDismissRequest = { showFeeDialog = false },
                containerColor = CardSurface,
                title = { Text("Nova faixa de deslocamento", style = MaterialTheme.typography.headlineSmall) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = regionName,
                            onValueChange = { regionName = it },
                            label = { Text("Bairro ou região") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = distance,
                            onValueChange = { distance = it },
                            label = { Text("Faixa de distância") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = feeAmount,
                            onValueChange = { feeAmount = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Taxa (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (regionName.isNotBlank()) {
                                onAddNeighborhoodFee(
                                    NeighborhoodFeeEntity(
                                        name = regionName.trim(),
                                        distanceRange = distance.trim(),
                                        fee = feeAmount.toDoubleOrNull() ?: 50.0,
                                        extraTravelMinutes = 25
                                    )
                                )
                                showFeeDialog = false
                            }
                        }
                    ) {
                        Text("Adicionar", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFeeDialog = false }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
fun PixSettingsScreen(
    profile: ArtistProfileEntity?,
    onBack: () -> Unit,
    onSaveProfile: (ArtistProfileEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Sinal via Pix",
            subtitle = "Reduza faltas reservando horário com sinal",
            onBack = onBack
        )

        if (profile == null) return

        var pixKeyType by remember(profile.id) { mutableStateOf(profile.pixKeyType) }
        var pixKey by remember(profile.id) { mutableStateOf(profile.pixKey) }
        var recipientName by remember(profile.id) { mutableStateOf(profile.pixRecipientName) }
        var depositType by remember(profile.id) { mutableStateOf(DepositType.fromDb(profile.depositType)) }
        var depositValueText by remember(profile.id) { mutableStateOf(profile.depositValue.toInt().toString()) }
        var depositNotice by remember(profile.id) { mutableStateOf(profile.depositNotice) }
        var cancellationPolicy by remember(profile.id) { mutableStateOf(profile.cancellationPolicy) }
        var saved by remember { mutableStateOf(false) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Sua chave Pix para recebimento", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Celular", "CPF/CNPJ", "E-mail", "Aleatória").forEach { type ->
                            FilterChip(
                                selected = pixKeyType == type,
                                onClick = { pixKeyType = type; saved = false },
                                label = { Text(type, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pixKey,
                        onValueChange = { pixKey = it; saved = false },
                        label = { Text("Chave Pix") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it; saved = false },
                        label = { Text("Nome do titular / studio") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Regra do sinal", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DepositType.entries.forEach { dt ->
                            FilterChip(
                                selected = depositType == dt,
                                onClick = {
                                    depositType = dt
                                    depositValueText = if (dt == DepositType.PERCENTAGE) "30" else "80"
                                    saved = false
                                },
                                label = { Text(dt.labelPt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DustyRose,
                                    selectedLabelColor = CardSurface
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val presets = if (depositType == DepositType.PERCENTAGE) listOf("20", "30", "50") else listOf("50", "80", "100")
                        presets.forEach { preset ->
                            FilterChip(
                                selected = depositValueText == preset,
                                onClick = { depositValueText = preset; saved = false },
                                label = { Text(if (depositType == DepositType.PERCENTAGE) "$preset%" else "R$ $preset") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = depositValueText,
                        onValueChange = { depositValueText = it.filter { c -> c.isDigit() || c == '.' }; saved = false },
                        label = { Text(if (depositType == DepositType.PERCENTAGE) "Porcentagem do sinal (%)" else "Valor fixo do sinal (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Avisos exibidos para a cliente", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = depositNotice,
                        onValueChange = { depositNotice = it; saved = false },
                        label = { Text("Aviso de reserva de horário") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cancellationPolicy,
                        onValueChange = { cancellationPolicy = it; saved = false },
                        label = { Text("Política de cancelamento e reagendamento") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = if (saved) "Regras do Pix salvas!" else "Salvar configurações do sinal",
                        onClick = {
                            val parsedVal = depositValueText.toDoubleOrNull()?.coerceAtLeast(1.0)
                                ?: if (depositType == DepositType.PERCENTAGE) 30.0 else 50.0
                            onSaveProfile(
                                profile.copy(
                                    pixKeyType = pixKeyType,
                                    pixKey = pixKey.trim(),
                                    pixRecipientName = recipientName.trim(),
                                    depositType = depositType.dbValue,
                                    depositValue = parsedVal,
                                    depositNotice = depositNotice.trim(),
                                    cancellationPolicy = cancellationPolicy.trim()
                                )
                            )
                            saved = true
                        },
                        containerColor = if (saved) SageGreen else DustyRose,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_pix_settings_button"
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
