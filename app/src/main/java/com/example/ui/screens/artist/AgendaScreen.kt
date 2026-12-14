package com.example.ui.screens.artist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.BlockedSlotEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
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
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SurfaceTinted
import com.example.ui.theme.WarmMutedText

private enum class AgendaViewMode(val label: String) {
    DIA("Dia"),
    SEMANA("Semana"),
    MES("Mês")
}

@Composable
fun AgendaScreen(
    appointments: List<AppointmentEntity>,
    blockedSlots: List<BlockedSlotEntity>,
    onOpenAppointmentDetail: (Long) -> Unit,
    onOpenScheduleSettings: () -> Unit
) {
    var mode by remember { mutableStateOf(AgendaViewMode.DIA) }
    val dateWindow = remember { SchedulingEngine.nextDaysIso(14) }
    var selectedDateIso by remember { mutableStateOf(SchedulingEngine.todayIso(0)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Agenda",
            subtitle = "Dia, semana, mês e bloqueios",
            trailing = {
                IconButton(
                    onClick = onOpenScheduleSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("agenda_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Configurar horários e bloqueios",
                        tint = DustyRoseDark
                    )
                }
            }
        )

        // View mode switcher (Dia / Semana / Mês)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AgendaViewMode.entries.forEach { item ->
                FilterChip(
                    selected = mode == item,
                    onClick = { mode = item },
                    label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("agenda_mode_${item.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DustyRose,
                        selectedLabelColor = CardSurface,
                        containerColor = CardSurface,
                        labelColor = EditorialBlack
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = mode == item,
                        borderColor = SubtleBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (mode) {
            AgendaViewMode.DIA -> {
                // Horizontal date picker strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(dateWindow) { dateIso ->
                        val isSelected = dateIso == selectedDateIso
                        val dayCount = appointments.count {
                            it.dateIso == dateIso && it.status != AppointmentStatus.CANCELADA.dbValue
                        }
                        val hasBlock = blockedSlots.any { it.dateIso == dateIso }
                        val parts = SchedulingEngine.formatDateWithWeekday(dateIso).split(",")

                        Surface(
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedDateIso = dateIso }
                                .testTag("agenda_day_$dateIso"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) EditorialBlack else CardSurface,
                            border = BorderStroke(1.dp, if (isSelected) EditorialBlack else SubtleBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = parts.firstOrNull()?.take(3) ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) ChampagneGoldSoft else WarmMutedText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = parts.getOrNull(1)?.trim()?.take(2) ?: dateIso.takeLast(2),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) CardSurface else EditorialBlack,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (dayCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) ChampagneGold else DustyRose)
                                        )
                                    }
                                    if (hasBlock) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(CrimsonAlert)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val dayAppointments = appointments.filter { it.dateIso == selectedDateIso }
                val dayBlocks = blockedSlots.filter { it.dateIso == selectedDateIso }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (dayBlocks.isNotEmpty()) {
                        items(dayBlocks, key = { "block_${it.id}" }) { block ->
                            BlockedSlotBanner(block = block)
                        }
                    }

                    if (dayAppointments.isEmpty()) {
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Dia livre em ${SchedulingEngine.formatDateWithWeekday(selectedDateIso)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Suas clientes podem agendar neste dia pelo link da bio, ou você pode bloquear horários.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SecondaryActionButton(
                                    text = "Bloquear dia ou horário",
                                    onClick = onOpenScheduleSettings,
                                    icon = Icons.Rounded.Block,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        items(dayAppointments, key = { it.id }) { appt ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                AppointmentCompactCard(
                                    appointment = appt,
                                    onClick = { onOpenAppointmentDetail(appt.id) }
                                )
                                if (appt.statusEnum != AppointmentStatus.CANCELADA && appt.statusEnum != AppointmentStatus.FALTA) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = null,
                                            tint = WarmMutedText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Intervalo automático pós-atendimento: +${appt.travelBufferMinutes} min (livre após ${SchedulingEngine.formatMinutes(appt.endMinutes + appt.travelBufferMinutes)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmMutedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            AgendaViewMode.SEMANA -> {
                val weekDates = SchedulingEngine.nextDaysIso(7)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(weekDates) { dateIso ->
                        val itemsForDay = appointments.filter { it.dateIso == dateIso }
                        val blocksForDay = blockedSlots.filter { it.dateIso == dateIso }
                        LuxuryCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = SchedulingEngine.formatDateWithWeekday(dateIso),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EditorialBlack
                                )
                                EditorialPillBadge(
                                    text = "${itemsForDay.size} atendimento(s)",
                                    containerColor = if (itemsForDay.isEmpty()) SurfaceTinted else DustyRoseSoft,
                                    contentColor = if (itemsForDay.isEmpty()) WarmMutedText else DustyRoseDark
                                )
                            }
                            if (blocksForDay.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                blocksForDay.forEach { block ->
                                    Text(
                                        text = "Bloqueio: ${if (block.fullDay) "Dia inteiro" else "${SchedulingEngine.formatMinutes(block.startMinutes)}-${SchedulingEngine.formatMinutes(block.endMinutes)}"} • ${block.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrimsonAlert
                                    )
                                }
                            }
                            if (itemsForDay.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                itemsForDay.forEach { appt ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenAppointmentDetail(appt.id) }
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${SchedulingEngine.formatMinutes(appt.startMinutes)} • ${appt.clientName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EditorialBlack
                                            )
                                            Text(
                                                text = "${appt.serviceName} (${appt.statusEnum.labelPt})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarmMutedText
                                            )
                                        }
                                        Text(
                                            text = SchedulingEngine.formatCurrency(appt.totalAmount),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DustyRoseDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            AgendaViewMode.MES -> {
                val monthDays = remember { SchedulingEngine.nextDaysIso(28) }
                val selectedMonthDayAppts = appointments.filter { it.dateIso == selectedDateIso }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Próximos 28 dias",
                                style = MaterialTheme.typography.titleMedium,
                                color = EditorialBlack
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            monthDays.chunked(7).forEach { weekRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    weekRow.forEach { dayIso ->
                                        val isSelected = dayIso == selectedDateIso
                                        val count = appointments.count {
                                            it.dateIso == dayIso && it.status != AppointmentStatus.CANCELADA.dbValue
                                        }
                                        val isBlocked = blockedSlots.any { it.dateIso == dayIso }
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.95f)
                                                .padding(vertical = 3.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { selectedDateIso = dayIso },
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isSelected -> DustyRose
                                                isBlocked -> CrimsonAlertSoft
                                                count > 0 -> ChampagneGoldSoft
                                                else -> OffWhiteBg
                                            },
                                            border = BorderStroke(1.dp, if (isSelected) DustyRose else SubtleBorder)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayIso.takeLast(2),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isSelected) CardSurface else EditorialBlack,
                                                    textAlign = TextAlign.Center
                                                )
                                                if (count > 0 || isBlocked) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                when {
                                                                    isSelected -> CardSurface
                                                                    isBlocked -> CrimsonAlert
                                                                    else -> SageGreen
                                                                }
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LegendDot(color = SageGreen, label = "Com agendamentos")
                                LegendDot(color = CrimsonAlert, label = "Bloqueado")
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Detalhes de ${SchedulingEngine.formatDateWithWeekday(selectedDateIso)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialBlack
                        )
                    }

                    if (selectedMonthDayAppts.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhum atendimento nesta data.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmMutedText
                            )
                        }
                    } else {
                        items(selectedMonthDayAppts, key = { "m_${it.id}" }) { appt ->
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
    }
}

@Composable
private fun BlockedSlotBanner(block: BlockedSlotEntity) {
    LuxuryCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = CrimsonAlertSoft,
        borderColor = CrimsonAlert.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Block,
                contentDescription = "Horário bloqueado",
                tint = CrimsonAlert,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = if (block.fullDay) {
                        "Dia inteiro bloqueado"
                    } else {
                        "Bloqueio: ${SchedulingEngine.formatMinutes(block.startMinutes)} às ${SchedulingEngine.formatMinutes(block.endMinutes)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = CrimsonAlert
                )
                Text(
                    text = block.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = EditorialBlack
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
    }
}
