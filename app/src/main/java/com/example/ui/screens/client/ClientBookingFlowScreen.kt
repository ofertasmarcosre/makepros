package com.example.ui.screens.client

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.ClientBookingDraft
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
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
import com.example.ui.theme.SurfaceTinted
import com.example.ui.theme.WarmMutedText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientBookingFlowScreen(
    draft: ClientBookingDraft,
    profile: ArtistProfileEntity?,
    services: List<ServiceEntity>,
    appointments: List<AppointmentEntity>,
    blockedSlots: List<BlockedSlotEntity>,
    neighborhoodFees: List<NeighborhoodFeeEntity>,
    onBack: () -> Unit,
    onUpdateDraft: ((ClientBookingDraft) -> ClientBookingDraft) -> Unit,
    onContinueToPix: () -> Unit
) {
    val activeServices = remember(services) { services.filter { it.isActive } }
    val selectedService = remember(draft.selectedServiceId, activeServices) {
        activeServices.firstOrNull { it.id == draft.selectedServiceId } ?: activeServices.firstOrNull()
    }
    val selectedNeighborhood = remember(draft.selectedNeighborhoodId, neighborhoodFees) {
        neighborhoodFees.firstOrNull { it.id == draft.selectedNeighborhoodId } ?: neighborhoodFees.firstOrNull()
    }

    val estimate = remember(selectedService, draft.peopleCount, draft.isHomeService, selectedNeighborhood, profile) {
        if (selectedService != null && profile != null) {
            SchedulingEngine.calculateEstimate(
                service = selectedService,
                peopleCount = draft.peopleCount,
                isHomeService = draft.isHomeService,
                neighborhood = selectedNeighborhood,
                profile = profile
            )
        } else null
    }

    val dateOptions = remember { SchedulingEngine.nextDaysIso(14) }

    val availableSlots = remember(draft.selectedDateIso, estimate, profile, appointments, blockedSlots) {
        if (profile != null && estimate != null) {
            SchedulingEngine.generateAvailableSlots(
                dateIso = draft.selectedDateIso,
                requestedDurationMinutes = estimate.totalDurationMinutes,
                requestedTravelBuffer = estimate.travelBufferMinutes,
                profile = profile,
                appointments = appointments,
                blockedSlots = blockedSlots
            )
        } else emptyList()
    }

    // Ensure selected slot remains valid if duration/date changes
    LaunchedEffect(availableSlots) {
        val currentSlotStillFree = availableSlots.any { it.isAvailable && it.startMinutes == draft.selectedStartMinutes }
        if (!currentSlotStillFree) {
            val firstFree = availableSlots.firstOrNull { it.isAvailable }?.startMinutes
            if (firstFree != draft.selectedStartMinutes) {
                onUpdateDraft { it.copy(selectedStartMinutes = firstFree) }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Solicitar agendamento",
            subtitle = profile?.studioName ?: "MakeAgenda Pro",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Service selection
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("1. Escolha o serviço ou pacote", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeServices.forEach { svc ->
                            val isSelected = selectedService?.id == svc.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onUpdateDraft {
                                            it.copy(
                                                selectedServiceId = svc.id,
                                                peopleCount = if (svc.isPackage) svc.includedPeopleCount else 1,
                                                eventType = if (svc.category.contains("Noiva", true)) "Noiva" else it.eventType
                                            )
                                        }
                                    }
                                    .testTag("booking_service_${svc.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) DustyRoseSoft else OffWhiteBg,
                                border = BorderStroke(1.2.dp, if (isSelected) DustyRose else SubtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = svc.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EditorialBlack
                                        )
                                        Text(
                                            text = "${SchedulingEngine.formatDuration(svc.durationMinutes)} • ${if (svc.isPackage) "Pacote (${svc.includedPeopleCount} pess.)" else svc.category}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmMutedText
                                        )
                                    }
                                    Text(
                                        text = SchedulingEngine.formatCurrency(svc.price),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DustyRoseDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Event Type & People Count
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("2. Tipo de evento e quantidade de pessoas", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Evento Social", "Noiva", "Madrinha", "Formanda").forEach { evt ->
                            FilterChip(
                                selected = draft.eventType == evt,
                                onClick = { onUpdateDraft { it.copy(eventType = evt) } },
                                label = { Text(evt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DustyRose,
                                    selectedLabelColor = CardSurface
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Quantas pessoas serão maquiadas?", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Soma automaticamente duração e valor no orçamento.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (draft.peopleCount > 1) {
                                        onUpdateDraft { it.copy(peopleCount = it.peopleCount - 1) }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceTinted)
                                    .testTag("people_minus_button")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Diminuir pessoas")
                            }
                            Text(
                                text = "${draft.peopleCount}",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            IconButton(
                                onClick = {
                                    if (draft.peopleCount < 10) {
                                        onUpdateDraft { it.copy(peopleCount = it.peopleCount + 1) }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DustyRoseSoft)
                                    .testTag("people_plus_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Aumentar pessoas", tint = DustyRoseDark)
                            }
                        }
                    }
                }
            }

            // 3. Studio vs Domicílio + Neighborhood Fee
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("3. Onde será o atendimento?", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LocationChoiceTile(
                            title = "No Studio",
                            subtitle = "Sem taxa",
                            icon = Icons.Rounded.Storefront,
                            selected = !draft.isHomeService,
                            onClick = { onUpdateDraft { it.copy(isHomeService = false) } },
                            modifier = Modifier.weight(1f).testTag("location_studio")
                        )
                        LocationChoiceTile(
                            title = "Em Domicílio",
                            subtitle = "Taxa por região",
                            icon = Icons.Rounded.Home,
                            selected = draft.isHomeService,
                            onClick = { onUpdateDraft { it.copy(isHomeService = true) } },
                            modifier = Modifier.weight(1f).testTag("location_home")
                        )
                    }

                    if (draft.isHomeService) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Selecione o bairro ou faixa de distância:", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            neighborhoodFees.forEach { fee ->
                                val isChosen = selectedNeighborhood?.id == fee.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onUpdateDraft { it.copy(selectedNeighborhoodId = fee.id) } },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isChosen) ChampagneGoldSoft else OffWhiteBg,
                                    border = BorderStroke(1.dp, if (isChosen) ChampagneGold else SubtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(fee.name, style = MaterialTheme.typography.labelLarge, color = EditorialBlack)
                                            Text(fee.distanceRange, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                                        }
                                        Text(
                                            text = "+ ${SchedulingEngine.formatCurrency(fee.fee)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ChampagneGoldDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.addressApprox,
                            onValueChange = { addr -> onUpdateDraft { it.copy(addressApprox = addr) } },
                            label = { Text("Bairro ou endereço aproximado (hotel, salão, casa)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 4. Date & Available Time Slot Picker
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("4. Escolha a data e horário", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Horários bloqueados ou já ocupados ficam indisponíveis automaticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dateOptions) { dateIso ->
                            val isSelected = draft.selectedDateIso == dateIso
                            val isDayBlocked = blockedSlots.any { it.dateIso == dateIso && it.fullDay }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onUpdateDraft { it.copy(selectedDateIso = dateIso) } },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSelected -> EditorialBlack
                                    isDayBlocked -> SurfaceTinted
                                    else -> OffWhiteBg
                                },
                                border = BorderStroke(1.dp, if (isSelected) EditorialBlack else SubtleBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = SchedulingEngine.formatDateWithWeekday(dateIso),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) ChampagneGoldSoft else EditorialBlack
                                    )
                                    if (isDayBlocked) {
                                        Text("Bloqueado", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val freeSlots = availableSlots.filter { it.isAvailable }
                    if (freeSlots.isEmpty()) {
                        Surface(
                            color = SurfaceTinted,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Não há horários livres nesta data para a duração selecionada (${SchedulingEngine.formatDuration(estimate?.totalDurationMinutes ?: 60)}). Escolha outra data acima.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableSlots.take(14).forEach { slot ->
                                val isSelected = draft.selectedStartMinutes == slot.startMinutes && slot.isAvailable
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = slot.isAvailable) {
                                            onUpdateDraft { it.copy(selectedStartMinutes = slot.startMinutes) }
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected -> DustyRose
                                        !slot.isAvailable -> SurfaceTinted
                                        else -> OffWhiteBg
                                    },
                                    border = BorderStroke(1.dp, if (isSelected) DustyRose else SubtleBorder)
                                ) {
                                    Text(
                                        text = if (slot.isAvailable) slot.label else "${slot.label} • X",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isSelected -> CardSurface
                                            !slot.isAvailable -> WarmMutedText.copy(alpha = 0.55f)
                                            else -> EditorialBlack
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Client Contact Form
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text("5. Seus dados para contato", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.clientName,
                        onValueChange = { v -> onUpdateDraft { it.copy(clientName = v) } },
                        label = { Text("Seu nome completo") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_client_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.clientWhatsapp,
                        onValueChange = { v -> onUpdateDraft { it.copy(clientWhatsapp = v) } },
                        label = { Text("WhatsApp com DDD (ex: 11 99999-9999)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_client_whatsapp_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draft.notes,
                        onValueChange = { v -> onUpdateDraft { it.copy(notes = v) } },
                        label = { Text("Observações (alergias, horário do evento, estilo)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Sticky Live Price Summary & CTA Bar
        if (estimate != null) {
            Surface(
                color = CardSurface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total estimado (${SchedulingEngine.formatDuration(estimate.totalDurationMinutes)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                            Text(
                                text = SchedulingEngine.formatCurrency(estimate.totalAmount),
                                style = MaterialTheme.typography.titleLarge,
                                color = EditorialBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        EditorialPillBadge(
                            text = "Sinal Pix: ${SchedulingEngine.formatCurrency(estimate.depositAmount)}",
                            containerColor = ChampagneGoldSoft,
                            contentColor = ChampagneGoldDark,
                            icon = Icons.Rounded.Pix
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val canProceed = selectedService != null && draft.selectedStartMinutes != null
                    PrimaryActionButton(
                        text = if (canProceed) "Continuar para sinal via Pix" else "Selecione um horário disponível",
                        onClick = onContinueToPix,
                        enabled = canProceed,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "booking_continue_pix_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationChoiceTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DustyRoseSoft else OffWhiteBg,
        border = BorderStroke(1.2.dp, if (selected) DustyRose else SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) DustyRoseDark else WarmMutedText,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = EditorialBlack)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
        }
    }
}
