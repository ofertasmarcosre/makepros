package com.example.ui.screens.sales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ArtistProfileEntity
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MakeAgendaTopBar
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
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
import com.example.ui.theme.SageGreenSoft
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

@Composable
fun PlansScreen(
    profile: ArtistProfileEntity?,
    onBack: () -> Unit,
    onSelectPlan: (planName: String, isAnnual: Boolean) -> Unit
) {
    var isAnnual by remember(profile?.isAnnualBilling) { mutableStateOf(profile?.isAnnualBilling ?: false) }
    var showWebhookGuide by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg)
    ) {
        MakeAgendaTopBar(
            title = "Planos e Assinatura",
            subtitle = "14 dias grátis • Sem fidelidade",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Trial & Annual Toggle Banner
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ChampagneGoldSoft,
                    borderColor = ChampagneGold.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Plano atual: ${profile?.activePlan ?: "PROFISSIONAL"}", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                            Text(
                                text = "Teste gratuito ativo (${profile?.trialDaysLeft ?: 14} dias restantes).",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGoldDark
                            )
                        }
                        EditorialPillBadge(
                            text = "14 dias grátis",
                            containerColor = EditorialBlack,
                            contentColor = ChampagneGoldSoft
                        )
                    }
                }
            }

            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cobrança anual", style = MaterialTheme.typography.titleSmall, color = EditorialBlack)
                            Text("Economize 20% (2 meses grátis)", style = MaterialTheme.typography.bodySmall, color = SageGreen)
                        }
                        Switch(
                            checked = isAnnual,
                            onCheckedChange = { isAnnual = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CardSurface, checkedTrackColor = SageGreen),
                            modifier = Modifier.testTag("annual_billing_switch")
                        )
                    }
                }
            }

            // Beta Founders Offer
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = EditorialBlack,
                    borderColor = ChampagneGold
                ) {
                    EditorialPillBadge(
                        text = "OFERTA TURMA BETA • 30 VAGAS",
                        containerColor = ChampagneGold,
                        contentColor = EditorialBlack,
                        icon = Icons.Rounded.AutoAwesome
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plano Profissional com preço de Essencial", style = MaterialTheme.typography.titleLarge, color = OffWhiteBg)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "As primeiras 30 maquiadoras pagam R$ 29,90/mês no Plano Profissional completo enquanto mantiverem a assinatura ativa + suporte direto no WhatsApp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OffWhiteBg.copy(alpha = 0.82f)
                    )
                }
            }

            // Plan 1: Essencial
            item {
                val priceLabel = if (isAnnual) "R$ 23,90/mês" else "R$ 29,90/mês"
                val annualNote = if (isAnnual) "Cobrado R$ 286,80/ano" else "Sem fidelidade, cancele quando quiser"
                val isCurrent = profile?.activePlan == "ESSENCIAL"

                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isCurrent) DustyRose else SubtleBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Plano Essencial", style = MaterialTheme.typography.headlineSmall, color = EditorialBlack)
                        if (isCurrent) {
                            EditorialPillBadge("Ativo", containerColor = SageGreenSoft, contentColor = SageGreen)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(priceLabel, style = MaterialTheme.typography.displayMedium, color = DustyRoseDark)
                    Text(annualNote, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        "Agenda organizada (dia, semana e mês)",
                        "Link público de agendamento para bio",
                        "Cadastro ilimitado de serviços",
                        "Ficha técnica da cliente e alergias",
                        "Mensagens prontas para WhatsApp"
                    ).forEach { feat ->
                        PlanFeatureRow(feat)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryActionButton(
                        text = if (isCurrent) "Plano Essencial selecionado" else "Escolher Plano Essencial",
                        onClick = { onSelectPlan("ESSENCIAL", isAnnual) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "select_plan_essencial"
                    )
                }
            }

            // Plan 2: Profissional
            item {
                val priceLabel = if (isAnnual) "R$ 39,90/mês" else "R$ 49,90/mês"
                val annualNote = if (isAnnual) "Cobrado R$ 478,80/ano" else "Mais completo para reduzir faltas"
                val isCurrent = profile?.activePlan == "PROFISSIONAL"

                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = DustyRoseSoft.copy(alpha = 0.32f),
                    borderColor = DustyRose
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampagneGoldDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Plano Profissional", style = MaterialTheme.typography.headlineSmall, color = EditorialBlack)
                        }
                        EditorialPillBadge(
                            text = if (isCurrent) "Ativo" else "Recomendado",
                            containerColor = DustyRose,
                            contentColor = CardSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(priceLabel, style = MaterialTheme.typography.displayMedium, color = EditorialBlack)
                    Text(annualNote, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        "Tudo do Plano Essencial",
                        "Cobrança de sinal via Pix configurável (% ou fixo)",
                        "Atendimento em domicílio com taxa por bairro",
                        "Pacotes para noivas, madrinhas e grupos",
                        "Controle financeiro simples (recebido x a receber)",
                        "Portfólio integrado na página da bio",
                        "Lembretes de confirmação antes do atendimento"
                    ).forEach { feat ->
                        PlanFeatureRow(feat)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = if (isCurrent) "Plano Profissional ativo" else "Ativar Plano Profissional",
                        onClick = { onSelectPlan("PROFISSIONAL", isAnnual) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "select_plan_profissional"
                    )
                }
            }

            // Expandable SaaS Payment & Webhook Integration Guide
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showWebhookGuide = !showWebhookGuide }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.SyncAlt, contentDescription = null, tint = DustyRoseDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Integração de assinatura (Asaas, Mercado Pago, Kiwify, Hotmart)", style = MaterialTheme.typography.titleSmall)
                        }
                        Icon(
                            imageVector = if (showWebhookGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = WarmMutedText
                        )
                    }
                    if (showWebhookGuide) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "1. Checkout recorrente: conecte um link de assinatura do Asaas, Mercado Pago, Kiwify ou Hotmart passando o e-mail/ID da maquiadora.\n\n" +
                                "2. Webhook automático: configure a URL do seu backend (ex: /webhooks/assinatura) com validação de assinatura secreta.\n\n" +
                                "3. Liberação e bloqueio:\n" +
                                "• Evento APPROVED / PAYMENT_CONFIRMED → marca status = ACTIVE e atualiza access_until (+30 ou +365 dias).\n" +
                                "• Evento OVERDUE → mantém 3 dias de tolerância com aviso no topo.\n" +
                                "• Evento CANCELED / REFUNDED → muda para READ_ONLY (ela ainda vê a agenda existente, mas o link público pausa até regularizar).",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PlanFeatureRow(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SageGreen, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = EditorialBlack)
    }
}
