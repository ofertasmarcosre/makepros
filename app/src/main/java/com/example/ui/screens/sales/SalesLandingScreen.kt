package com.example.ui.screens.sales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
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
import com.example.ui.theme.SageGreenSoft
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmMutedText

private data class FaqItem(val question: String, val answer: String)

@Composable
fun SalesLandingScreen(
    onStartTrialSignup: () -> Unit,
    onLogin: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenDemoBioLink: () -> Unit
) {
    val faqs = remember {
        listOf(
            FaqItem(
                "“Minhas clientes só chamam no WhatsApp”",
                "Você não precisa obrigar ninguém a sair do WhatsApp. Quando a cliente chamar pedindo preço ou horário, você só envia seu link do MakeAgenda Pro. Ela escolhe serviço, data e vê o valor do sinal na hora — e você continua o atendimento no WhatsApp com mensagens prontas."
            ),
            FaqItem(
                "“Não entendo de tecnologia”",
                "O MakeAgenda Pro foi desenhado para usar no celular entre um atendimento e outro. Em menos de 5 minutos você cadastra seus serviços, coloca sua chave Pix e já recebe o link pronto para colar na bio do Instagram."
            ),
            FaqItem(
                "“Já uso agenda de papel”",
                "A agenda de papel não responde clientes enquanto você está maquiando, não calcula taxa de deslocamento, não soma horário de noiva com madrinhas e não cobra o sinal via Pix. O MakeAgenda Pro elimina esse trabalho repetitivo."
            ),
            FaqItem(
                "“É caro para mim”",
                "Uma única falta no mês já representa R$ 180 a R$ 300 de prejuízo no seu horário. O plano Essencial custa R$ 29,90/mês e o Profissional R$ 49,90/mês — menos que uma fração de um atendimento, com 14 dias grátis para testar sem risco."
            ),
            FaqItem(
                "“Minhas clientes não vão pagar sinal”",
                "Quando o pedido de sinal parece improviso na conversa, muitas clientes resistem. Quando aparece dentro de uma página profissional com regras claras e Pix organizado, a cliente percebe seriedade e valoriza muito mais o seu horário."
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Brand Header & Hero
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorialBlack)
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MakeAgenda Pro",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhiteBg
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onLogin)
                            .testTag("sales_login_button"),
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, tint = ChampagneGoldSoft, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Entrar", style = MaterialTheme.typography.labelMedium, color = OffWhiteBg)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                EditorialPillBadge(
                    text = "Feito exclusivamente para maquiadoras",
                    containerColor = ChampagneGold.copy(alpha = 0.24f),
                    contentColor = ChampagneGoldSoft,
                    icon = Icons.Rounded.AutoAwesome
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Pare de perder tempo no WhatsApp e levar prejuízo com clientes que faltam.",
                    style = MaterialTheme.typography.displayMedium,
                    color = OffWhiteBg
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "MakeAgenda Pro: sua agenda de maquiagem organizada, com agendamento pelo link da bio, sinal no Pix e confirmação pronta, sem depender de conversas bagunçadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhiteBg.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Hero image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero_1797214425358),
                        contentDescription = "Estúdio profissional de maquiagem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))
                            )
                    )
                    Text(
                        text = "Link profissional na bio • Sinal no Pix • Ficha da cliente",
                        style = MaterialTheme.typography.labelMedium,
                        color = CardSurface,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrimaryActionButton(
                    text = "Começar teste grátis de 14 dias",
                    onClick = onStartTrialSignup,
                    containerColor = DustyRose,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "sales_hero_cta"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryActionButton(
                    text = "Ver exemplo do Link da Bio",
                    onClick = onOpenDemoBioLink,
                    icon = Icons.Rounded.OpenInNew,
                    borderColor = ChampagneGold,
                    contentColor = ChampagneGoldSoft,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "sales_demo_bio_button"
                )
            }
        }

        // Pain points section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Você se identifica com essa rotina?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = CrimsonAlertSoft.copy(alpha = 0.55f),
                    borderColor = CrimsonAlert.copy(alpha = 0.25f)
                ) {
                    listOf(
                        "Responde 15 vezes o preço no WhatsApp e a cliente desaparece.",
                        "Separa horário, recusa outras clientes e leva falta sem aviso.",
                        "Se enrola para somar tempo e valor de noiva, mãe e madrinhas.",
                        "Calcula taxa de deslocamento na hora e esquece de cobrar certo.",
                        "Não lembra o tom de pele ou alergia da cliente do último evento."
                    ).forEach { pain ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(pain, style = MaterialTheme.typography.bodyMedium, color = EditorialBlack)
                        }
                    }
                }
            }
        }

        // 3 Simple Steps
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Como funciona em 3 passos",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )
                StepCard("1", "Configure em 5 minutos", "Cadastre seus serviços, pacotes de noiva, horários, bairros de deslocamento e o valor do sinal via Pix.")
                StepCard("2", "Coloque seu link na bio", "Sua cliente vê seu portfólio, escolhe serviço, data, quantidade de pessoas e recebe o orçamento + Pix na hora.")
                StepCard("3", "Aprove e confirme com 1 toque", "Você recebe tudo organizado no app, aprova se quiser e envia lembretes prontos pelo WhatsApp.")
            }
        }

        // Pix & Bridal/Groups Benefits
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SageGreenSoft.copy(alpha = 0.65f),
                    borderColor = SageGreen.copy(alpha = 0.25f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Pix, contentDescription = null, tint = SageGreen, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menos faltas com sinal via Pix", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Defina 30%, 50% ou valor fixo. A cliente já vê claramente que o horário só fica reservado após o sinal, evitando constrangimento ao cobrar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EditorialBlack
                    )
                }

                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ChampagneGoldSoft,
                    borderColor = ChampagneGold.copy(alpha = 0.45f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = ChampagneGoldDark, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ideal para noivas, madrinhas e grupos", style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Crie combos prontos ou deixe a cliente escolher a quantidade de pessoas. O sistema soma automaticamente o tempo total, o valor e a taxa de deslocamento.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EditorialBlack
                    )
                }
            }
        }

        // WhatsApp vs MakeAgenda Pro Comparison
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "WhatsApp solto vs. MakeAgenda Pro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    ComparisonRow("Orçamentos", "Digita tudo toda vez", "Calculado na hora pelo link")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                    ComparisonRow("Faltas", "Horário perdido sem sinal", "Sinal Pix claro antes de reservar")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                    ComparisonRow("Domicílio", "Estima frete no improviso", "Taxa automática por bairro")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SubtleBorder)
                    ComparisonRow("Ficha técnica", "Anotações perdidas", "Pele, alergias e histórico salvos")
                }
            }
        }

        // Honest Social Proof Slot (no invented testimonials!)
        item {
            LuxuryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = DustyRoseSoft.copy(alpha = 0.55f),
                borderColor = DustyRose.copy(alpha = 0.3f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = DustyRoseDark, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Turma Beta Fundadoras", style = MaterialTheme.typography.titleMedium, color = DustyRoseDark)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Espaço reservado para depoimentos reais das primeiras maquiadoras da turma beta. Não usamos depoimentos inventados — estamos construindo junto com profissionais reais.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EditorialBlack
                )
            }
        }

        // Plans Preview CTA
        item {
            LuxuryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = EditorialBlack,
                borderColor = ChampagneGold.copy(alpha = 0.5f)
            ) {
                Text("Planos simples, sem taxa por agendamento", style = MaterialTheme.typography.headlineSmall, color = OffWhiteBg)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Essencial: R$ 29,90/mês\n• Profissional (com Pix, domicílio, pacotes e caixa): R$ 49,90/mês\n• 14 dias grátis para testar + condição especial para usuárias beta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OffWhiteBg.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(14.dp))
                PrimaryActionButton(
                    text = "Ver planos e oferta beta",
                    onClick = onOpenPlans,
                    containerColor = ChampagneGold,
                    contentColor = EditorialBlack,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "sales_open_plans_button"
                )
            }
        }

        // FAQ & Objection Handling
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Perguntas frequentes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EditorialBlack
                )
                faqs.forEach { faq ->
                    ExpandableFaqCard(faq)
                }
            }
        }

        // Final CTA
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                PrimaryActionButton(
                    text = "Criar minha conta grátis (14 dias)",
                    onClick = onStartTrialSignup,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "sales_final_cta"
                )
            }
        }
    }
}

@Composable
private fun StepCard(number: String, title: String, desc: String) {
    LuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DustyRose),
                contentAlignment = Alignment.Center
            ) {
                Text(number, style = MaterialTheme.typography.titleSmall, color = CardSurface, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = EditorialBlack)
                Spacer(modifier = Modifier.height(2.dp))
                Text(desc, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
            }
        }
    }
}

@Composable
private fun ComparisonRow(topic: String, before: String, after: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(topic, style = MaterialTheme.typography.labelLarge, color = EditorialBlack)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(before, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
            }
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SageGreen, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(after, style = MaterialTheme.typography.bodySmall, color = EditorialBlack, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ExpandableFaqCard(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }
    LuxuryCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { expanded = !expanded },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = faq.question,
                style = MaterialTheme.typography.titleSmall,
                color = EditorialBlack,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Recolher" else "Expandir",
                tint = DustyRoseDark
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = faq.answer,
                style = MaterialTheme.typography.bodySmall,
                color = WarmMutedText
            )
        }
    }
}
