package com.example.ui.screens.artist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MetricCard
import com.example.ui.components.PublicLinkShareCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.WhatsAppActionButton
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openWhatsAppMessage
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningSoft
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDark
import com.example.ui.theme.DustyRoseSoft
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

@Composable
fun DashboardScreen(
    profile: ArtistProfileEntity?,
    appointments: List<AppointmentEntity>,
    onOpenAgenda: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenAppointmentDetail: (Long) -> Unit,
    onOpenServices: () -> Unit,
    onOpenScheduleSettings: () -> Unit,
    onOpenPixSettings: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenPublicPage: () -> Unit,
    onMarkReminderSent: (AppointmentEntity) -> Unit
) {
    val context = LocalContext.current
    val today = SchedulingEngine.todayIso(0)
    val tomorrow = SchedulingEngine.todayIso(1)

    val pendingCount = appointments.count {
        it.status == AppointmentStatus.PENDENTE.dbValue ||
            it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
    }
    val todayAppointments = appointments.filter {
        it.dateIso == today && it.status != AppointmentStatus.CANCELADA.dbValue
    }
    val receivedTotal = appointments.sumOf { appt ->
        when {
            appt.remainingPaid -> appt.totalAmount
            appt.depositPaid -> appt.depositAmount
            else -> 0.0
        }
    }
    val pendingReceivable = appointments
        .filter {
            it.status == AppointmentStatus.CONFIRMADA.dbValue ||
                it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
        }
        .sumOf { appt ->
            if (appt.depositPaid) appt.remainingAmount else appt.totalAmount
        }

    val needsReminder = appointments.firstOrNull {
        (it.dateIso == today || it.dateIso == tomorrow) &&
            it.status == AppointmentStatus.CONFIRMADA.dbValue &&
            !it.reminderSent
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Artist Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_artist_portrait_1797214423834),
                    contentDescription = "Foto da maquiadora",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(2.dp, ChampagneGold, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Olá, ${profile?.name?.substringBefore(" ") ?: "Maquiadora"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EditorialBlack
                    )
                    Text(
                        text = "${profile?.studioName ?: "Studio Beauty"} • ${profile?.city ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                EditorialPillBadge(
                    text = profile?.activePlan ?: "PRO",
                    containerColor = ChampagneGoldSoft,
                    contentColor = ChampagneGoldDark,
                    icon = Icons.Rounded.WorkspacePremium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenPlans)
                        .testTag("dashboard_plan_badge")
                )
            }
        }

        // Public Bio Link Card
        item {
            val slug = profile?.publicSlug ?: "camila-ferreira"
            PublicLinkShareCard(
                slug = slug,
                onCopyLink = {
                    copyToClipboard(
                        context,
                        "Link da Bio",
                        "https://makeagendapro.app/$slug",
                        "Link da bio copiado! Cole no seu Instagram."
                    )
                },
                onOpenPublicPage = onOpenPublicPage
            )
        }

        // Smart Confirmation Reminder Banner
        if (needsReminder != null && profile != null) {
            item {
                LuxuryCard(
                    containerColor = ChampagneGoldSoft,
                    borderColor = ChampagneGold.copy(alpha = 0.5f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Lembrete de confirmação",
                            tint = ChampagneGoldDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lembrete de confirmação",
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampagneGoldDark
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${needsReminder.clientName} tem ${needsReminder.serviceName} (${SchedulingEngine.formatDateShort(needsReminder.dateIso)} às ${SchedulingEngine.formatMinutes(needsReminder.startMinutes)}). Confirme pelo WhatsApp com 1 toque.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    WhatsAppActionButton(
                        text = "Enviar confirmação para ${needsReminder.clientName.substringBefore(" ")}",
                        onClick = {
                            val msg = SchedulingEngine.whatsappReminderMessage(needsReminder, profile)
                            onMarkReminderSent(needsReminder)
                            openWhatsAppMessage(context, needsReminder.clientWhatsapp, msg)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "dashboard_send_reminder_button"
                    )
                }
            }
        }

        // Key Metrics 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Solicitações",
                        value = "$pendingCount",
                        caption = "Pendentes / sinal",
                        accentColor = AmberWarning,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenRequests)
                            .testTag("metric_requests_card")
                    )
                    MetricCard(
                        label = "Hoje na agenda",
                        value = "${todayAppointments.size}",
                        caption = SchedulingEngine.formatDateShort(today),
                        accentColor = DustyRose,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenAgenda)
                            .testTag("metric_today_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Recebido",
                        value = SchedulingEngine.formatCurrency(receivedTotal),
                        caption = "Sinais + concluídos",
                        accentColor = SageGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "A receber",
                        value = SchedulingEngine.formatCurrency(pendingReceivable),
                        caption = "Saldo agendado",
                        accentColor = ChampagneGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Configuration Shortcuts
        item {
            SectionHeader(title = "Atalhos rápidos")
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickShortcutPill(
                        title = "Serviços",
                        subtitle = "Preços e pacotes",
                        icon = Icons.Rounded.Brush,
                        tint = DustyRose,
                        bg = DustyRoseSoft,
                        onClick = onOpenServices,
                        testTag = "shortcut_services"
                    )
                }
                item {
                    QuickShortcutPill(
                        title = "Horários",
                        subtitle = "Agenda e bloqueios",
                        icon = Icons.Rounded.Schedule,
                        tint = EditorialBlack,
                        bg = CardSurface,
                        onClick = onOpenScheduleSettings,
                        testTag = "shortcut_schedule"
                    )
                }
                item {
                    QuickShortcutPill(
                        title = "Sinal Pix",
                        subtitle = "Regras e chave",
                        icon = Icons.Rounded.Pix,
                        tint = SageGreen,
                        bg = CardSurface,
                        onClick = onOpenPixSettings,
                        testTag = "shortcut_pix"
                    )
                }
                item {
                    QuickShortcutPill(
                        title = "Planos",
                        subtitle = "Teste 14 dias",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = ChampagneGoldDark,
                        bg = ChampagneGoldSoft,
                        onClick = onOpenPlans,
                        testTag = "shortcut_plans"
                    )
                }
            }
        }

        // Today's Agenda Preview
        item {
            SectionHeader(
                title = "Atendimentos de hoje",
                actionLabel = "Ver agenda",
                onActionClick = onOpenAgenda
            )
        }

        if (todayAppointments.isEmpty()) {
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nenhum atendimento para hoje.",
                        style = MaterialTheme.typography.titleMedium,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Compartilhe seu link da bio nos Stories para preencher os horários livres.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                }
            }
        } else {
            items(todayAppointments, key = { it.id }) { appt ->
                AppointmentCompactCard(
                    appointment = appt,
                    onClick = { onOpenAppointmentDetail(appt.id) }
                )
            }
        }

        // Pending Requests Spotlight
        val pendingList = appointments.filter {
            it.status == AppointmentStatus.PENDENTE.dbValue ||
                it.status == AppointmentStatus.AGUARDANDO_SINAL.dbValue
        }.take(2)
        if (pendingList.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Aguardando sua ação",
                    actionLabel = "Ver todos",
                    onActionClick = onOpenRequests
                )
            }
            items(pendingList, key = { "pending_${it.id}" }) { appt ->
                AppointmentCompactCard(
                    appointment = appt,
                    onClick = { onOpenAppointmentDetail(appt.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickShortcutPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .width(134.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = EditorialBlack,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = WarmMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppointmentCompactCard(
    appointment: AppointmentEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("appointment_card_${appointment.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appointment.clientName,
                    style = MaterialTheme.typography.titleMedium,
                    color = EditorialBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${appointment.serviceName} • ${appointment.peopleCount} pessoa(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = appointment.statusEnum)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AccessTime,
                    contentDescription = null,
                    tint = DustyRose,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${SchedulingEngine.formatDateShort(appointment.dateIso)} • ${SchedulingEngine.formatMinutes(appointment.startMinutes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EditorialBlack
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (appointment.isHomeService) Icons.Rounded.Home else Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = ChampagneGoldDark,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (appointment.isHomeService) "Domicílio" else "Studio",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = SchedulingEngine.formatCurrency(appointment.totalAmount),
                style = MaterialTheme.typography.titleSmall,
                color = DustyRoseDark,
                fontWeight = FontWeight.Bold
            )
        }

        if (appointment.depositPaid) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sinal pago: ${SchedulingEngine.formatCurrency(appointment.depositAmount)} • Restante: ${SchedulingEngine.formatCurrency(appointment.remainingAmount)}",
                style = MaterialTheme.typography.bodySmall,
                color = SageGreen
            )
        } else if (appointment.statusEnum == AppointmentStatus.PENDENTE || appointment.statusEnum == AppointmentStatus.AGUARDANDO_SINAL) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sinal previsto: ${SchedulingEngine.formatCurrency(appointment.depositAmount)} (aguardando Pix)",
                style = MaterialTheme.typography.bodySmall,
                color = AmberWarning
            )
        }
    }
}
