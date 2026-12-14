package com.example.data.repository

import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.DepositType
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class BookingEstimate(
    val serviceSubtotal: Double,
    val travelFee: Double,
    val totalAmount: Double,
    val depositAmount: Double,
    val remainingAmount: Double,
    val totalDurationMinutes: Int,
    val travelBufferMinutes: Int
)

data class TimeSlotOption(
    val startMinutes: Int,
    val label: String,
    val isAvailable: Boolean,
    val unavailableReason: String? = null
)

object SchedulingEngine {

    private val brLocale = Locale("pt", "BR")

    fun formatCurrency(value: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(brLocale)
        return formatter.format(value)
    }

    fun formatMinutes(minutesFromMidnight: Int): String {
        val h = (minutesFromMidnight / 60).coerceIn(0, 23)
        val m = (minutesFromMidnight % 60).coerceIn(0, 59)
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun formatDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}min"
            h > 0 -> "${h}h"
            else -> "${m}min"
        }
    }

    fun todayIso(offsetDays: Int = 0): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    fun formatDateShort(dateIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date: Date = parser.parse(dateIso) ?: return dateIso
            val fmt = SimpleDateFormat("dd MMM", brLocale)
            fmt.format(date).replace(".", "").replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            dateIso
        }
    }

    fun formatDateWithWeekday(dateIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date: Date = parser.parse(dateIso) ?: return dateIso
            val fmt = SimpleDateFormat("EEE, dd/MM", brLocale)
            fmt.format(date).replace(".", "").replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            dateIso
        }
    }

    fun dayOfWeekFromIso(dateIso: String): Int {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(dateIso) ?: return Calendar.MONDAY
            val cal = Calendar.getInstance()
            cal.time = date
            cal.get(Calendar.DAY_OF_WEEK) // 1=Sun .. 7=Sat
        } catch (_: Exception) {
            Calendar.MONDAY
        }
    }

    fun nextDaysIso(count: Int = 21): List<String> = (0 until count).map { todayIso(it) }

    fun calculateEstimate(
        service: ServiceEntity,
        peopleCount: Int,
        isHomeService: Boolean,
        neighborhood: NeighborhoodFeeEntity?,
        profile: ArtistProfileEntity
    ): BookingEstimate {
        val safePeople = max(1, peopleCount)
        val subtotal: Double
        val totalDuration: Int

        if (service.isPackage) {
            val extraPeople = (safePeople - service.includedPeopleCount).coerceAtLeast(0)
            subtotal = service.price + (extraPeople * service.extraPersonPrice)
            totalDuration = service.durationMinutes + (extraPeople * service.extraPersonDurationMinutes)
        } else {
            subtotal = service.price * safePeople
            totalDuration = service.durationMinutes * safePeople
        }

        val travelFee = if (isHomeService) (neighborhood?.fee ?: 45.0) else 0.0
        val travelBuffer = profile.travelBufferMinutes +
            if (isHomeService) (neighborhood?.extraTravelMinutes ?: 15) else 0

        val total = subtotal + travelFee
        val deposit = when (DepositType.fromDb(profile.depositType)) {
            DepositType.PERCENTAGE -> ((total * (profile.depositValue / 100.0)) * 100.0).roundToInt() / 100.0
            DepositType.FIXED -> profile.depositValue.coerceAtMost(total)
        }
        val remaining = (total - deposit).coerceAtLeast(0.0)

        return BookingEstimate(
            serviceSubtotal = subtotal,
            travelFee = travelFee,
            totalAmount = total,
            depositAmount = deposit,
            remainingAmount = remaining,
            totalDurationMinutes = totalDuration,
            travelBufferMinutes = travelBuffer
        )
    }

    fun generateAvailableSlots(
        dateIso: String,
        requestedDurationMinutes: Int,
        requestedTravelBuffer: Int,
        profile: ArtistProfileEntity,
        appointments: List<AppointmentEntity>,
        blockedSlots: List<BlockedSlotEntity>
    ): List<TimeSlotOption> {
        val workingDays = profile.workingDaysCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        val dow = dayOfWeekFromIso(dateIso)
        if (!workingDays.contains(dow)) {
            return emptyList()
        }

        val dayBlocks = blockedSlots.filter { it.dateIso == dateIso }
        if (dayBlocks.any { it.fullDay }) {
            return emptyList()
        }

        val activeDayAppointments = appointments.filter {
            it.dateIso == dateIso &&
                it.status != AppointmentStatus.CANCELADA.dbValue &&
                it.status != AppointmentStatus.FALTA.dbValue
        }

        val slots = mutableListOf<TimeSlotOption>()
        val step = 30
        var cursor = profile.workStartMinutes
        while (cursor + requestedDurationMinutes <= profile.workEndMinutes) {
            val candidateStart = cursor
            val candidateEnd = cursor + requestedDurationMinutes + requestedTravelBuffer

            val blockedMatch = dayBlocks.firstOrNull { block ->
                candidateStart < block.endMinutes && (cursor + requestedDurationMinutes) > block.startMinutes
            }

            val conflictMatch = activeDayAppointments.firstOrNull { appt ->
                val apptStart = appt.startMinutes
                val apptEndWithBuffer = appt.endMinutes + appt.travelBufferMinutes
                candidateStart < apptEndWithBuffer && candidateEnd > apptStart
            }

            val available = blockedMatch == null && conflictMatch == null
            val reason = when {
                blockedMatch != null -> "Bloqueado"
                conflictMatch != null -> "Ocupado"
                else -> null
            }

            slots.add(
                TimeSlotOption(
                    startMinutes = cursor,
                    label = formatMinutes(cursor),
                    isAvailable = available,
                    unavailableReason = reason
                )
            )
            cursor += step
        }
        return slots
    }

    fun generatePixCopyPaste(
        pixKey: String,
        recipientName: String,
        city: String,
        amount: Double,
        referenceId: String
    ): String {
        val cleanName = recipientName.take(25).uppercase(Locale.US).replace(" ", "")
        val cleanCity = city.take(15).uppercase(Locale.US).replace(" ", "")
        val formattedAmount = String.format(Locale.US, "%.2f", amount)
        return "00020126580014BR.GOV.BCB.PIX0136$pixKey" +
            "520400005303986540${formattedAmount.length}$formattedAmount" +
            "5802BR59${cleanName.length.toString().padStart(2, '0')}$cleanName" +
            "60${cleanCity.length.toString().padStart(2, '0')}$cleanCity" +
            "62140510MKPRO$referenceId" +
            "6304A9F2"
    }

    fun buildWhatsAppUrl(phoneRaw: String, message: String): String {
        val digits = phoneRaw.filter { it.isDigit() }
        val normalized = if (digits.startsWith("55")) digits else "55$digits"
        val encoded = java.net.URLEncoder.encode(message, "UTF-8")
        return "https://wa.me/$normalized?text=$encoded"
    }

    fun whatsappApprovalWithPixMessage(
        appointment: AppointmentEntity,
        profile: ArtistProfileEntity
    ): String {
        val location = if (appointment.isHomeService) {
            "Em domicílio (${appointment.neighborhood})"
        } else {
            "No ${profile.studioName}"
        }
        return "Olá, ${appointment.clientName}! Recebi seu pedido pelo MakeAgenda Pro.\n\n" +
            "Serviço: ${appointment.serviceName} (${appointment.peopleCount} pessoa(s))\n" +
            "Data: ${formatDateWithWeekday(appointment.dateIso)} às ${formatMinutes(appointment.startMinutes)}\n" +
            "Local: $location\n" +
            "Valor total: ${formatCurrency(appointment.totalAmount)}\n" +
            "Sinal para reservar o horário: ${formatCurrency(appointment.depositAmount)}\n\n" +
            "Chave Pix (${profile.pixKeyType}): ${profile.pixKey}\n" +
            "Assim que enviar o comprovante, confirmo sua reserva na agenda."
    }

    fun whatsappReminderMessage(
        appointment: AppointmentEntity,
        profile: ArtistProfileEntity
    ): String {
        val location = if (appointment.isHomeService) {
            "em domicílio (${appointment.neighborhood})"
        } else {
            "no ${profile.studioName}"
        }
        return "Oi, ${appointment.clientName}! Passando para confirmar sua maquiagem " +
            "(${appointment.serviceName}) no dia ${formatDateWithWeekday(appointment.dateIso)} " +
            "às ${formatMinutes(appointment.startMinutes)}, $location.\n\n" +
            "Dica: venha com a pele limpa e hidratada. Qualquer ajuste, me avise por aqui!"
    }

    fun whatsappRescheduleMessage(
        appointment: AppointmentEntity,
        suggestedTime: String = "15:30"
    ): String {
        return "Olá, ${appointment.clientName}! Vi seu pedido para ${appointment.serviceName} no dia " +
            "${formatDateWithWeekday(appointment.dateIso)}. Esse horário acabou de preencher, " +
            "mas tenho disponibilidade às $suggestedTime no mesmo dia. Fica bom para você?"
    }

    fun whatsappPostAppointmentMessage(
        appointment: AppointmentEntity,
        profile: ArtistProfileEntity
    ): String {
        return "Obrigada por confiar no meu trabalho, ${appointment.clientName}! " +
            "Espero que tenha amado sua produção. Se postar foto, pode marcar ${profile.instagramHandle}! " +
            "Quando precisar novamente, minha agenda fica sempre atualizada aqui: makeagendapro.app/${profile.publicSlug}"
    }
}
