package com.example.ui.screens.client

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pix
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.ServiceEntity
import com.example.data.repository.SchedulingEngine
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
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

private data class PortfolioShowcaseItem(
    val title: String,
    val tag: String,
    val imageRes: Int
)

@Composable
fun PublicBioPageScreen(
    profile: ArtistProfileEntity?,
    services: List<ServiceEntity>,
    onStartBooking: (Long?) -> Unit
) {
    val activeServices = services.filter { it.isActive }
    val portfolio = listOf(
        PortfolioShowcaseItem("Noiva Clássica • Pele Glow", "Noivas", R.drawable.img_portfolio_bridal_1797214423490),
        PortfolioShowcaseItem("Social Glam • Iluminado", "Formandas & Festas", R.drawable.img_portfolio_glam_1797214425720),
        PortfolioShowcaseItem("Studio & Kit Premium", "Atendimento VIP", R.drawable.img_studio_hero_1797214425358)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Editorial Hero Header with Overlapping Portrait
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero_1797214425358),
                    contentDescription = "Capa do studio da maquiadora",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.45f))
                            )
                        )
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp),
                    shape = RoundedCornerShape(50),
                    color = EditorialBlack.copy(alpha = 0.78f)
                ) {
                    Text(
                        text = "makeagendapro.app/${profile?.publicSlug ?: "camila-ferreira"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGoldSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Overlapping artist avatar
                Image(
                    painter = painterResource(id = R.drawable.img_artist_portrait_1797214423834),
                    contentDescription = "Foto da maquiadora",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp)
                        .offset(y = 38.dp)
                        .size(86.dp)
                        .clip(CircleShape)
                        .border(3.dp, OffWhiteBg, CircleShape)
                        .border(1.5.dp, ChampagneGold, CircleShape)
                )
            }
        }

        // Artist Identity & CTA
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 46.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile?.name ?: "Camila Ferreira",
                        style = MaterialTheme.typography.displayMedium,
                        color = EditorialBlack
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Profissional verificada",
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "${profile?.studioName ?: "Studio Camila Ferreira Beauty"} • ${profile?.instagramHandle ?: "@camilaferreiramakeup"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DustyRoseDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialPillBadge(
                        text = profile?.city ?: "São Paulo - SP",
                        containerColor = CardSurface,
                        contentColor = EditorialBlack,
                        icon = Icons.Rounded.LocationOn
                    )
                    EditorialPillBadge(
                        text = "Studio & Domicílio",
                        containerColor = ChampagneGoldSoft,
                        contentColor = ChampagneGoldDark,
                        icon = Icons.Rounded.Home
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = profile?.bio ?: "Especialista em maquiagem social, noivas, madrinhas e formandas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmMutedText
                )
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryActionButton(
                    text = "Agendar horário online",
                    onClick = { onStartBooking(activeServices.firstOrNull()?.id) },
                    icon = Icons.Rounded.CalendarMonth,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "public_page_book_cta"
                )
            }
        }

        // Editorial Portfolio Gallery
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Portfólio selecionado",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(portfolio) { item ->
                    Box(
                        modifier = Modifier
                            .width(205.dp)
                            .height(255.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = item.imageRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            EditorialPillBadge(
                                text = item.tag,
                                containerColor = ChampagneGold.copy(alpha = 0.9f),
                                contentColor = EditorialBlack
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = CardSurface
                            )
                        }
                    }
                }
            }
        }

        // Services & Starting Prices
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Serviços e valores",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(activeServices, key = { it.id }) { service ->
            LuxuryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .testTag("public_service_${service.id}"),
                onClick = { onStartBooking(service.id) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EditorialPillBadge(
                            text = if (service.isPackage) "${service.category} • Pacote" else service.category,
                            containerColor = if (service.isPackage) ChampagneGoldSoft else DustyRoseSoft,
                            contentColor = if (service.isPackage) ChampagneGoldDark else DustyRoseDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = service.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = EditorialBlack
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = service.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "A partir de",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmMutedText
                        )
                        Text(
                            text = SchedulingEngine.formatCurrency(service.price),
                            style = MaterialTheme.typography.titleMedium,
                            color = DustyRoseDark,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = WarmMutedText, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = SchedulingEngine.formatDuration(service.durationMinutes),
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                    }
                }
            }
        }

        // Transparent Booking & Pix Deposit Policy Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            LuxuryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                containerColor = ChampagneGoldSoft,
                borderColor = ChampagneGold.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Pix, contentDescription = null, tint = SageGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Como funciona a reserva",
                        style = MaterialTheme.typography.titleSmall,
                        color = EditorialBlack
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = profile?.depositNotice ?: "O horário só fica reservado após o pagamento do sinal via Pix.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EditorialBlack,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile?.cancellationPolicy ?: "Reagendamento gratuito com até 48h de antecedência.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText
                )
            }
        }
    }
}
