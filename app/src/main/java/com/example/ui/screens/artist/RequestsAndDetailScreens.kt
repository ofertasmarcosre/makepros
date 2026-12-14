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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.openWhatsAppMessage
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningSoft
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
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

@Composable
fun PendingRequestsScreen(
    appointments: List<AppointmentEntity>,
    profile: ArtistProfileEntity?,
    onOpenDetail: (Long) -> Unit,
    onApprove: (AppointmentEntity) -> Unit,
    onConfirmDeposit: (AppointmentEntity) -> Unit,
    onDecline: (AppointmentEntity) -> Unit
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("PENDENTES") }

    val filtered = remember(appointments, filter) {
        when (filter) {
            "PENDENTES" -> appointments.filter { it.status == AppointmentStatus.PENDENTE.dbValue }
            "SINAL" -> appointments.filter { it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue }
            else -> appointments.filter {
                it.status == AppointmentStatus.PENDENTE.dbValue ||
                    it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Solicitações",
            subtitle = "Aprove pedidos e confirme sinais via Pix"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "PENDENTES" to "Pendentes",
                "SINAL" to "Aguard. sinal",
                "TODOS" to "Todos"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DustyRose,
                        selectedLabelColor = CardSurface,
                        containerColor = CardSurface
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filter == key,
                        borderColor = SubtleBorder
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Tudo em dia por aqui!",
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Novas solicitações feitas pelo seu link da bio aparecerão organizadas aqui com valor, deslocamento e sinal calculados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { appt ->
                    LuxuryCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("request_card_${appt.id}"),
                        onClick = { onOpenDetail(appt.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                EditorialPillBadge(
                                    text = "${appt.eventType} • ${appt.peopleCount} pessoa(s)",
                                    containerColor = ChampagneGoldSoft,
                                    contentColor = ChampagneGoldDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = appt.clientName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EditorialBlack
                                )
                                Text(
                                    text = appt.serviceName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DustyRoseDark
                                )
                            }
                            StatusBadge(status = appt.statusEnum)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${SchedulingEngine.formatDateWithWeekday(appt.dateIso)} às ${SchedulingEngine.formatMinutes(appt.startMinutes)} (${SchedulingEngine.formatDuration(appt.totalDurationMinutes)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = EditorialBlack
                        )
                        Text(
                            text = if (appt.isHomeService) {
                                "Em domicílio • ${appt.neighborhood} (+${SchedulingEngine.formatCurrency(appt.travelFee)})"
                            } else {
                                "No Studio • ${appt.neighborhood}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )

                        if (appt.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Obs: ${appt.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EditorialBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = SubtleBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Total estimado", style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                                Text(
                                    text = SchedulingEngine.formatCurrency(appt.totalAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Sinal Pix", style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                                Text(
                                    text = SchedulingEngine.formatCurrency(appt.depositAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SageGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (appt.statusEnum == AppointmentStatus.PENDENTE) {
                                PrimaryActionButton(
                                    text = "Aprovar",
                                    onClick = { onApprove(appt) },
                                    icon = Icons.Rounded.CheckCircle,
                                    modifier = Modifier.weight(1f),
                                    testTag = "approve_request_${appt.id}"
                                )
                            } else {
                                PrimaryActionButton(
                                    text = "Confirmar Pix",
                                    onClick = { onConfirmDeposit(appt) },
                                    icon = Icons.Rounded.Pix,
                                    containerColor = SageGreen,
                                    modifier = Modifier.weight(1f),
                                    testTag = "confirm_pix_${appt.id}"
                                )
                            }
                            SecondaryActionButton(
                                text = "Recusar",
                                onClick = { onDecline(appt) },
                                borderColor = CrimsonAlert.copy(alpha = 0.45f),
                                contentColor = CrimsonAlert,
                                modifier = Modifier.weight(0.85f),
                                testTag = "decline_request_${appt.id}"
                            )
                        }

                        if (profile != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            WhatsAppActionButton(
                                text = "Enviar aprovação e chave Pix no WhatsApp",
                                onClick = {
                                    val msg = SchedulingEngine.whatsappApprovalWithPixMessage(appt, profile)
                                    openWhatsAppMessage(context, appt.clientWhatsapp, msg)
                                },
                                filled = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppointmentDetailScreen(
    appointment: AppointmentEntity?,
    profile: ArtistProfileEntity?,
    onBack: () -> Unit,
    onOpenClientProfile: (Long) -> Unit,
    onApprove: (AppointmentEntity) -> Unit,
    onConfirmDeposit: (AppointmentEntity) -> Unit,
    onDeclineOrCancel: (AppointmentEntity) -> Unit,
    onMarkCompleted: (AppointmentEntity, String, String) -> Unit,
    onMarkNoShow: (AppointmentEntity) -> Unit,
    onMarkReminderSent: (AppointmentEntity) -> Unit
) {
    val context = LocalContext.current
    var showCompleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Detalhes do atendimento",
            subtitle = appointment?.let { "#${it.id} • ${it.eventType}" },
            onBack = onBack
        )

        if (appointment == null) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Agendamento não encontrado.", style = MaterialTheme.typography.titleMedium)
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(status = appointment.statusEnum)
                        EditorialPillBadge(
                            text = "${appointment.peopleCount} pessoa(s)",
                            containerColor = ChampagneGoldSoft,
                            contentColor = ChampagneGoldDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = appointment.serviceName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = DustyRose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${SchedulingEngine.formatDateWithWeekday(appointment.dateIso)} • ${SchedulingEngine.formatMinutes(appointment.startMinutes)} às ${SchedulingEngine.formatMinutes(appointment.endMinutes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EditorialBlack,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = WarmMutedText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Duração: ${SchedulingEngine.formatDuration(appointment.totalDurationMinutes)} (+${appointment.travelBufferMinutes} min deslocamento/intervalo)",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (appointment.isHomeService) Icons.Rounded.Home else Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = ChampagneGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (appointment.isHomeService) {
                                "Em domicílio • ${appointment.addressApprox.ifBlank { appointment.neighborhood }}"
                            } else {
                                "No Studio • ${appointment.neighborhood}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = EditorialBlack
                        )
                    }
                }
            }

            // Client Quick Link Card
            item {
                LuxuryCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_client_from_detail"),
                    onClick = { onOpenClientProfile(appointment.clientId) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = DustyRose, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(appointment.clientName, style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                                Text(
                                    text = "WhatsApp: ${appointment.clientWhatsapp} • Ver ficha técnica",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DustyRoseDark
                                )
                            }
                        }
                    }
                    if (appointment.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = OffWhiteBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = appointment.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = EditorialBlack,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Financial Breakdown
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Resumo financeiro", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(10.dp))
                    FinanceRow("Serviço (${appointment.peopleCount}x)", SchedulingEngine.formatCurrency(appointment.serviceSubtotal))
                    if (appointment.travelFee > 0) {
                        FinanceRow("Taxa de deslocamento", SchedulingEngine.formatCurrency(appointment.travelFee))
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                    FinanceRow("Valor total", SchedulingEngine.formatCurrency(appointment.totalAmount), bold = true)
                    FinanceRow(
                        label = if (appointment.depositPaid) "Sinal Pix (Pago)" else "Sinal Pix (Pendente)",
                        value = SchedulingEngine.formatCurrency(appointment.depositAmount),
                        highlightColor = if (appointment.depositPaid) SageGreen else AmberWarning
                    )
                    FinanceRow(
                        label = if (appointment.remainingPaid) "Saldo restante (Pago • ${appointment.paymentMethod})" else "Saldo restante no dia",
                        value = SchedulingEngine.formatCurrency(appointment.remainingAmount),
                        highlightColor = if (appointment.remainingPaid) SageGreen else EditorialBlack
                    )
                }
            }

            // Primary Status Actions
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Ações do agendamento", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(10.dp))

                    when (appointment.statusEnum) {
                        AppointmentStatus.PENDENTE -> {
                            PrimaryActionButton(
                                text = "Aprovar e solicitar sinal Pix",
                                onClick = { onApprove(appointment) },
                                icon = Icons.Rounded.CheckCircle,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "detail_approve_button"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SecondaryActionButton(
                                text = "Recusar solicitação",
                                onClick = { onDeclineOrCancel(appointment) },
                                icon = Icons.Rounded.Close,
                                borderColor = CrimsonAlert,
                                contentColor = CrimsonAlert,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AppointmentStatus.AGUARDANDO_SINAL -> {
                            PrimaryActionButton(
                                text = "Confirmar recebimento do sinal Pix",
                                onClick = { onConfirmDeposit(appointment) },
                                icon = Icons.Rounded.Pix,
                                containerColor = SageGreen,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "detail_confirm_deposit_button"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SecondaryActionButton(
                                text = "Cancelar reserva",
                                onClick = { onDeclineOrCancel(appointment) },
                                borderColor = CrimsonAlert,
                                contentColor = CrimsonAlert,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        AppointmentStatus.CONFIRMADA -> {
                            PrimaryActionButton(
                                text = "Concluir e registrar pagamento restante",
                                onClick = { showCompleteDialog = true },
                                icon = Icons.Rounded.CheckCircle,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "detail_complete_button"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SecondaryActionButton(
                                    text = "Marcar falta",
                                    onClick = { onMarkNoShow(appointment) },
                                    icon = Icons.Rounded.WarningAmber,
                                    borderColor = CrimsonAlert,
                                    contentColor = CrimsonAlert,
                                    modifier = Modifier.weight(1f),
                                    testTag = "detail_no_show_button"
                                )
                                SecondaryActionButton(
                                    text = "Cancelar",
                                    onClick = { onDeclineOrCancel(appointment) },
                                    borderColor = SubtleBorder,
                                    contentColor = WarmMutedText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        else -> {
                            Surface(
                                color = OffWhiteBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Status atual: ${appointment.statusEnum.labelPt}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmMutedText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Ready-to-Send WhatsApp Message Templates
            if (profile != null) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Mensagens prontas para WhatsApp",
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Economize tempo enviando mensagens profissionais já preenchidas com os dados desta cliente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        WhatsAppActionButton(
                            text = "Enviar confirmação + chave Pix do sinal",
                            onClick = {
                                openWhatsAppMessage(
                                    context,
                                    appointment.clientWhatsapp,
                                    SchedulingEngine.whatsappApprovalWithPixMessage(appointment, profile)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        WhatsAppActionButton(
                            text = if (appointment.reminderSent) "Reenviar lembrete de confirmação" else "Enviar lembrete antes do atendimento",
                            onClick = {
                                onMarkReminderSent(appointment)
                                openWhatsAppMessage(
                                    context,
                                    appointment.clientWhatsapp,
                                    SchedulingEngine.whatsappReminderMessage(appointment, profile)
                                )
                            },
                            filled = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        WhatsAppActionButton(
                            text = "Sugerir alteração de horário",
                            onClick = {
                                openWhatsAppMessage(
                                    context,
                                    appointment.clientWhatsapp,
                                    SchedulingEngine.whatsappRescheduleMessage(appointment)
                                )
                            },
                            filled = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        WhatsAppActionButton(
                            text = "Agradecimento pós-atendimento",
                            onClick = {
                                openWhatsAppMessage(
                                    context,
                                    appointment.clientWhatsapp,
                                    SchedulingEngine.whatsappPostAppointmentMessage(appointment, profile)
                                )
                            },
                            filled = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showCompleteDialog && appointment != null) {
        var selectedMethod by remember { mutableStateOf("Pix") }
        var postNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            containerColor = CardSurface,
            title = {
                Text("Finalizar atendimento", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Saldo restante: ${SchedulingEngine.formatCurrency(appointment.remainingAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SageGreen
                    )
                    Text("Forma de pagamento do restante:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Pix", "Cartão", "Dinheiro").forEach { method ->
                            FilterChip(
                                selected = selectedMethod == method,
                                onClick = { selectedMethod = method },
                                label = { Text(method) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = postNotes,
                        onValueChange = { postNotes = it },
                        label = { Text("Observações da cliente (base, batom, etc.)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onMarkCompleted(appointment, selectedMethod, postNotes)
                        showCompleteDialog = false
                    }
                ) {
                    Text("Confirmar conclusão", color = DustyRoseDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text("Voltar", color = WarmMutedText)
                }
            }
        )
    }
}

@Composable
private fun FinanceRow(
    label: String,
    value: String,
    bold: Boolean = false,
    highlightColor: androidx.compose.ui.graphics.Color = EditorialBlack
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (bold) EditorialBlack else WarmMutedText
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = highlightColor
        )
    }
}
