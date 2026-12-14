package com.example.ui.screens.client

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.ClientBookingDraft
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.StylizedQrCode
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
import com.example.ui.theme.EditorialBlack
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenSoft
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

@Composable
fun PixDepositScreen(
    draft: ClientBookingDraft,
    profile: ArtistProfileEntity?,
    services: List<ServiceEntity>,
    neighborhoodFees: List<NeighborhoodFeeEntity>,
    onBack: () -> Unit,
    onSubmitBooking: (depositPaidNow: Boolean) -> Unit
) {
    val context = LocalContext.current
    val selectedService = services.firstOrNull { it.id == draft.selectedServiceId } ?: services.firstOrNull()
    val selectedNeighborhood = neighborhoodFees.firstOrNull { it.id == draft.selectedNeighborhoodId } ?: neighborhoodFees.firstOrNull()

    val estimate = remember(selectedService, draft, selectedNeighborhood, profile) {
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

    val pixCopyPaste = remember(profile, estimate) {
        if (profile != null && estimate != null) {
            SchedulingEngine.generatePixCopyPaste(
                pixKey = profile.pixKey,
                recipientName = profile.pixRecipientName,
                city = profile.city,
                amount = estimate.depositAmount,
                referenceId = "2026"
            )
        } else ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Pagamento do sinal Pix",
            subtitle = "Garanta a reserva do seu horário",
            onBack = onBack
        )

        if (profile == null || selectedService == null || estimate == null) return

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mandatory reservation clarity banner
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AmberWarningSoft,
                    borderColor = AmberWarning.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = profile.depositNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = EditorialBlack,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Summary Breakdown
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${selectedService.name} (${draft.peopleCount} pessoa(s))",
                        style = MaterialTheme.typography.titleMedium,
                        color = EditorialBlack
                    )
                    Text(
                        text = "${SchedulingEngine.formatDateWithWeekday(draft.selectedDateIso)} às ${SchedulingEngine.formatMinutes(draft.selectedStartMinutes ?: 600)} • ${if (draft.isHomeService) "Domicílio (${selectedNeighborhood?.name ?: ""})" else "No Studio"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SubtleBorder)
                    SummaryRow("Serviço(s)", SchedulingEngine.formatCurrency(estimate.serviceSubtotal))
                    if (estimate.travelFee > 0) {
                        SummaryRow("Deslocamento", SchedulingEngine.formatCurrency(estimate.travelFee))
                    }
                    SummaryRow("Total estimado", SchedulingEngine.formatCurrency(estimate.totalAmount))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SubtleBorder)
                    SummaryRow(
                        label = "Sinal agora via Pix",
                        value = SchedulingEngine.formatCurrency(estimate.depositAmount),
                        highlight = SageGreen,
                        large = true
                    )
                    SummaryRow(
                        label = "Restante no dia do atendimento",
                        value = SchedulingEngine.formatCurrency(estimate.remainingAmount)
                    )
                }
            }

            // QR Code & Pix Copy-Paste Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Pix, contentDescription = null, tint = SageGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Escaneie ou copie o código Pix",
                                style = MaterialTheme.typography.titleMedium,
                                color = EditorialBlack
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        StylizedQrCode(seedText = pixCopyPaste, sizeDp = 176.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Titular: ${profile.pixRecipientName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EditorialBlack
                        )
                        Text(
                            text = "Chave (${profile.pixKeyType}): ${profile.pixKey}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SecondaryActionButton(
                            text = "Copiar código Pix Copia e Cola",
                            onClick = {
                                copyToClipboard(
                                    context,
                                    "Pix Copia e Cola",
                                    pixCopyPaste,
                                    "Código Pix copiado! Abra o app do seu banco para pagar."
                                )
                            },
                            icon = Icons.Rounded.ContentCopy,
                            borderColor = SageGreen,
                            contentColor = SageGreen,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "copy_pix_code_button"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Modo protótipo: nenhuma cobrança bancária real será feita.",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmMutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Action Buttons (Pay deposit or send for approval)
            item {
                PrimaryActionButton(
                    text = "Já paguei o sinal • Confirmar pedido",
                    onClick = { onSubmitBooking(true) },
                    icon = Icons.Rounded.CheckCircle,
                    containerColor = SageGreen,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "submit_booking_paid_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryActionButton(
                    text = "Enviar pedido para aprovação primeiro",
                    onClick = { onSubmitBooking(false) },
                    borderColor = DustyRose,
                    contentColor = DustyRoseDark,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "submit_booking_pending_button"
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun BookingConfirmationScreen(
    appointment: AppointmentEntity?,
    profile: ArtistProfileEntity?,
    onBackToPublicPage: () -> Unit,
    onOpenInArtistDashboard: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(SageGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Solicitação enviada",
                    tint = SageGreen,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Solicitação registrada!",
                style = MaterialTheme.typography.displayMedium,
                color = EditorialBlack,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (appointment?.depositPaid == true) {
                    "Recebemos a confirmação do seu sinal. A maquiadora revisará sua reserva e enviará a confirmação final pelo WhatsApp."
                } else {
                    "Seu pedido foi enviado para ${profile?.name ?: "a maquiadora"}. Lembre-se: o horário só fica garantido após o sinal via Pix."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMutedText,
                textAlign = TextAlign.Center
            )
        }

        if (appointment != null) {
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Resumo do pedido", style = MaterialTheme.typography.titleMedium)
                        StatusBadge(status = appointment.statusEnum)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SummaryRow("Cliente", appointment.clientName)
                    SummaryRow("Serviço", "${appointment.serviceName} (${appointment.peopleCount}x)")
                    SummaryRow(
                        "Data e hora",
                        "${SchedulingEngine.formatDateWithWeekday(appointment.dateIso)} • ${SchedulingEngine.formatMinutes(appointment.startMinutes)}"
                    )
                    SummaryRow("Local", if (appointment.isHomeService) "Domicílio (${appointment.neighborhood})" else "No Studio")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                    SummaryRow("Valor total", SchedulingEngine.formatCurrency(appointment.totalAmount))
                    SummaryRow(
                        label = "Sinal via Pix",
                        value = SchedulingEngine.formatCurrency(appointment.depositAmount),
                        highlight = if (appointment.depositPaid) SageGreen else AmberWarning
                    )
                    SummaryRow("Restante no dia", SchedulingEngine.formatCurrency(appointment.remainingAmount))
                }
            }
        }

        // Clear Cancellation & Rescheduling Rules
        item {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = ChampagneGoldSoft,
                borderColor = ChampagneGold.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ChampagneGoldDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Regras de cancelamento e reagendamento", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldDark)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = profile?.cancellationPolicy ?: "Reagendamento gratuito com até 48h de antecedência.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EditorialBlack
                )
            }
        }

        item {
            if (appointment != null && profile != null) {
                WhatsAppActionButton(
                    text = "Enviar comprovante no WhatsApp",
                    onClick = {
                        val msg = "Olá, ${profile.name}! Acabei de solicitar meu agendamento pelo MakeAgenda Pro:\n" +
                            "• ${appointment.serviceName} (${appointment.peopleCount} pessoa(s))\n" +
                            "• ${SchedulingEngine.formatDateWithWeekday(appointment.dateIso)} às ${SchedulingEngine.formatMinutes(appointment.startMinutes)}\n" +
                            "• Sinal Pix: ${SchedulingEngine.formatCurrency(appointment.depositAmount)}"
                        openWhatsAppMessage(context, profile.whatsappNumber, msg)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "confirmation_whatsapp_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            PrimaryActionButton(
                text = "Ver este pedido no Painel da Maquiadora",
                onClick = onOpenInArtistDashboard,
                modifier = Modifier.fillMaxWidth(),
                testTag = "confirmation_go_artist_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            SecondaryActionButton(
                text = "Voltar para a página pública",
                onClick = onBackToPublicPage,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    highlight: androidx.compose.ui.graphics.Color = EditorialBlack,
    large: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (large) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (large) EditorialBlack else WarmMutedText
        )
        Text(
            text = value,
            style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = highlight
        )
    }
}
